package dev.pulpd.pulp.impl.scheduler.tick;

import dev.pulpd.pulp.impl.scheduler.async.AsyncWorkers;
import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.run.TaskRunner;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.task.TaskFactory;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Times every task by server ticks, running synchronous tasks on the ticking thread and handing
 * asynchronous ones to worker threads when they fall due.
 *
 * <p>A task that throws is logged and if it repeats still runs again. Tasks of a plugin that was
 * disabled are dropped instead of run. An asynchronous task is timed from the tick it was handed
 * over, not from when it finishes.
 *
 * <p>A task scheduled with no delay while a tick is in progress runs in that same tick. A task
 * that keeps scheduling itself with no delay therefore keeps the tick from ending.
 *
 * <p>{@link #tick()} must be called by one thread only; scheduling may come from any thread.
 */
public final class TickScheduler {

    private final TaskQueue queue;
    private final TaskFactory tasks;
    private final TaskRunner runner;
    private final AsyncWorkers workers;
    private final AtomicLong currentTick = new AtomicLong();
    private volatile PulpTask running;

    /**
     * Creates a scheduler at tick 0.
     *
     * @param queue holds the waiting tasks
     * @param tasks builds new tasks
     * @param runner runs a synchronous task and logs its failure
     * @param workers runs asynchronous tasks
     */
    public TickScheduler(TaskQueue queue, TaskFactory tasks, TaskRunner runner, AsyncWorkers workers) {
        this.queue = queue;
        this.tasks = tasks;
        this.runner = runner;
        this.workers = workers;
    }

    /**
     * Schedules a task.
     *
     * @param plugin the owning plugin, which must be enabled
     * @param job what to run, handed the task
     * @param sync true to run on the server thread, false to run on a worker thread
     * @param delay ticks to wait before the first run; negative counts as 0
     * @param period ticks between runs; 0 counts as 1, -1 or any lower value means run once
     * @return the queued task
     * @throws IllegalPluginAccessException if the plugin is disabled
     */
    public PulpTask schedule(Plugin plugin, Consumer<? super BukkitTask> job, boolean sync, long delay, long period) {
        if (!plugin.isEnabled())
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        PulpTask task = this.tasks.create(plugin, job, sync, this.currentTick.get() + Math.max(delay, 0),
                normalise(period));
        this.queue.add(task);
        return task;
    }

    /**
     * Advances one tick and runs every task that is due, including those that become due while it
     * runs.
     */
    public void tick() {
        long tick = this.currentTick.incrementAndGet();
        this.queue.drain();
        PulpTask task;
        while ((task = this.queue.pollDue(tick)) != null) {
            runOne(task, tick);
            this.queue.drain();
        }
    }

    /**
     * Tells whether the ticking thread is running a synchronous task right now. May be called from
     * any thread.
     *
     * @param taskId the id of the task
     * @return true while that task runs
     */
    public boolean isRunning(int taskId) {
        PulpTask current = this.running;
        return current != null && current.getTaskId() == taskId;
    }

    /**
     * Runs one due task, then queues it again if it repeats or forgets it. An asynchronous task
     * that runs once is not forgotten here after it is handed to the workers.
     *
     * @param task the due task
     * @param tick the current tick
     */
    private void runOne(PulpTask task, long tick) {
        boolean enabled = task.getOwner().isEnabled();
        if (enabled) dispatch(task);
        if (task.repeats() && !task.isCancelled() && task.getOwner().isEnabled()) {
            task.advance(tick);
            this.queue.reschedule(task);
        } else if (!enabled || task.isSync() || task.repeats()) this.queue.forget(task);
    }

    private void dispatch(PulpTask task) {
        if (task.isSync()) runNow(task);
        else this.workers.execute(task);
    }

    private void runNow(PulpTask task) {
        this.running = task;
        try {
            this.runner.run(task);
        } finally {
            this.running = null;
        }
    }

    private static long normalise(long period) {
        if (period == 0) return 1;
        return Math.max(period, PulpTask.NO_REPEATING);
    }
}
