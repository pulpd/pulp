package dev.pulpd.pulp.impl.scheduler.queue;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Keeps the tasks that are waiting or running, and orders the waiting ones by the tick they are
 * due.
 *
 * <p>Any thread may call {@link #add(PulpTask)} or cancel tasks. {@link #drain()},
 * {@link #pollDue(long)} and {@link #reschedule(PulpTask)} must only be called from the ticking
 * thread.
 *
 * @implNote Newly added tasks wait in a lock free inbox until {@link #drain()} moves them into the
 *           order.
 */
public final class TaskQueue {

    private final Queue<PulpTask> inbox = new ConcurrentLinkedQueue<>();
    private final Queue<PulpTask> ordered = new PriorityQueue<>();
    private final Map<Integer, PulpTask> live = new ConcurrentHashMap<>();

    /**
     * Creates an empty queue.
     */
    public TaskQueue() {}

    /**
     * Accepts a task from any thread. Joins the order at the next {@link #drain()}
     *
     * @param task the task to queue
     */
    public void add(PulpTask task) {
        this.live.put(task.getTaskId(), task);
        this.inbox.add(task);
    }

    /**
     * Moves everything from the inbox to the order.
     *
     * <p>Must be called on the ticking thread.
     */
    public void drain() {
        PulpTask task;
        while ((task = this.inbox.poll()) != null)
            this.ordered.add(task);
    }

    /**
     * Takes the next task that is due, skipping cancelled ones.
     *
     * <p>Must be called on the ticking thread.
     *
     * @param tick the current tick
     * @return the task, or null when nothing more is due
     */
    public PulpTask pollDue(long tick) {
        PulpTask head;
        while ((head = this.ordered.peek()) != null) {
            if (!head.isCancelled() && head.nextRun() > tick) return null;
            this.ordered.poll();
            if (!head.isCancelled()) return head;
        }
        return null;
    }

    /**
     * Puts a repeating task back after its run.
     *
     * <p>Must be called on the ticking thread.
     *
     * @param task the task with its next run already set
     */
    public void reschedule(PulpTask task) {
        this.ordered.add(task);
    }

    /**
     * Stops tracking a task that finished or was cancelled.
     *
     * @param task the task to forget
     */
    public void forget(PulpTask task) {
        this.live.remove(task.getTaskId(), task);
    }

    /**
     * Cancels one task by id.
     *
     * @param id the task id
     */
    public void cancel(int id) {
        PulpTask task = this.live.get(id);
        if (task != null) task.cancel();
    }

    /**
     * Cancels every task a plugin owns.
     *
     * @param plugin the owning plugin
     */
    public void cancelAll(Plugin plugin) {
        for (PulpTask task : this.live.values())
            if (task.getOwner().equals(plugin)) task.cancel();
    }

    /**
     * Tells whether a task with this id is waiting or running and has not been cancelled.
     *
     * @param id the task id
     * @return true if it is still queued
     */
    public boolean isQueued(int id) {
        return this.live.containsKey(id);
    }

    /**
     * Lists the tasks that are still queued, ordered by id.
     *
     * @return a snapshot
     */
    public List<PulpTask> snapshot() {
        List<PulpTask> tasks = new ArrayList<>(this.live.values());
        tasks.sort(Comparator.comparingInt(PulpTask::getTaskId));
        return tasks;
    }
}
