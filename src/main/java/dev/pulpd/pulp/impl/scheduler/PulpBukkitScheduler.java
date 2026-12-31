package dev.pulpd.pulp.impl.scheduler;

import dev.pulpd.pulp.impl.scheduler.async.AsyncWorkers;
import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.tick.TickScheduler;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;

/**
 * Gives plugin's Bukkit's scheduler on top of Pulp's tick scheduler, task queue and async workers.
 *
 * <p>The {@code runTask...} methods accept a {@link Runnable}, a {@link Consumer} or a
 * {@link BukkitRunnable}, and the legacy methods that return an id accept a {@link Runnable}.
 * The legacy methods that take a {@code BukkitRunnable} throw {@link UnsupportedOperationException};
 * such a task is scheduled through its own {@code runTask...} methods, which call back into this
 * scheduler.
 *
 * <p>A delay below zero counts as zero, a period of zero counts as one tick, and a period below -1
 * counts as -1, which does not repeat.
 *
 * <p>Scheduling may come from any thread; {@code getPendingTasks()} returns a snapshot.
 */
public final class PulpBukkitScheduler implements BukkitScheduler {

    private static final long NO_REPEATING = PulpTask.NO_REPEATING;

    private final TickScheduler ticks;
    private final TaskQueue queue;
    private final AsyncWorkers workers;

    /**
     * Creates the scheduler.
     *
     * @param ticks times and queues tasks
     * @param queue finds, lists and cancels queued tasks
     * @param workers tells which asynchronous tasks are running
     */
    public PulpBukkitScheduler(TickScheduler ticks, TaskQueue queue, AsyncWorkers workers) {
        this.ticks = ticks;
        this.queue = queue;
        this.workers = workers;
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, Runnable task, long delay) {
        return scheduleSyncRepeatingTask(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, BukkitRunnable task, long delay) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskLater");
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, Runnable task) {
        return scheduleSyncDelayedTask(plugin, task, 0L);
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, BukkitRunnable task) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTask");
    }

    @Override
    public int scheduleSyncRepeatingTask(Plugin plugin, Runnable task, long delay, long period) {
        return runTaskTimer(plugin, task, delay, period).getTaskId();
    }

    @Override
    public int scheduleSyncRepeatingTask(Plugin plugin, BukkitRunnable task, long delay, long period) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskTimer");
    }

    @Override
    public int scheduleAsyncDelayedTask(Plugin plugin, Runnable task, long delay) {
        return scheduleAsyncRepeatingTask(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public int scheduleAsyncDelayedTask(Plugin plugin, Runnable task) {
        return scheduleAsyncDelayedTask(plugin, task, 0L);
    }

    @Override
    public int scheduleAsyncRepeatingTask(Plugin plugin, Runnable task, long delay, long period) {
        return runTaskTimerAsynchronously(plugin, task, delay, period).getTaskId();
    }

    @Override
    public <T> Future<T> callSyncMethod(Plugin plugin, Callable<T> task) {
        validate(plugin, task);
        FutureTask<T> future = new FutureTask<>(task);
        this.ticks.schedule(plugin, _ -> future.run(), true, 0L, NO_REPEATING);
        return future;
    }

    @Override
    public void cancelTask(int taskId) {
        if (taskId > 0) this.queue.cancel(taskId);
    }

    @Override
    public void cancelTasks(Plugin plugin) {
        validate(plugin);
        this.queue.cancelAll(plugin);
    }

    @Override
    public boolean isCurrentlyRunning(int taskId) {
        return this.ticks.isRunning(taskId) || this.workers.isRunning(taskId);
    }

    @Override
    public boolean isQueued(int taskId) {
        return taskId > 0 && this.queue.isQueued(taskId);
    }

    @Override
    public List<BukkitWorker> getActiveWorkers() {
        return this.workers.active();
    }

    @Override
    public List<BukkitTask> getPendingTasks() {
        return List.copyOf(this.queue.snapshot());
    }

    @Override
    public BukkitTask runTask(Plugin plugin, Runnable task) throws IllegalArgumentException {
        return runTaskLater(plugin, task, 0L);
    }

    @Override
    public void runTask(Plugin plugin, Consumer<? super BukkitTask> task) throws IllegalArgumentException {
        runTaskLater(plugin, task, 0L);
    }

    @Override
    public BukkitTask runTask(Plugin plugin, BukkitRunnable task) throws IllegalArgumentException {
        return task.runTask(plugin);
    }

    @Override
    public BukkitTask runTaskAsynchronously(Plugin plugin, Runnable task) throws IllegalArgumentException {
        return runTaskLaterAsynchronously(plugin, task, 0L);
    }

    @Override
    public void runTaskAsynchronously(Plugin plugin, Consumer<? super BukkitTask> task) throws IllegalArgumentException {
        runTaskLaterAsynchronously(plugin, task, 0L);
    }

    @Override
    public BukkitTask runTaskAsynchronously(Plugin plugin, BukkitRunnable task) throws IllegalArgumentException {
        return task.runTaskAsynchronously(plugin);
    }

    @Override
    public BukkitTask runTaskLater(Plugin plugin, Runnable task, long delay) throws IllegalArgumentException {
        return runTaskTimer(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public void runTaskLater(Plugin plugin, Consumer<? super BukkitTask> task, long delay) throws IllegalArgumentException {
        runTaskTimer(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public BukkitTask runTaskLater(Plugin plugin, BukkitRunnable task, long delay) throws IllegalArgumentException {
        return task.runTaskLater(plugin, delay);
    }

    @Override
    public BukkitTask runTaskLaterAsynchronously(Plugin plugin, Runnable task, long delay) throws IllegalArgumentException {
        return runTaskTimerAsynchronously(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public void runTaskLaterAsynchronously(Plugin plugin, Consumer<? super BukkitTask> task, long delay) throws IllegalArgumentException {
        runTaskTimerAsynchronously(plugin, task, delay, NO_REPEATING);
    }

    @Override
    public BukkitTask runTaskLaterAsynchronously(Plugin plugin, BukkitRunnable task, long delay) throws IllegalArgumentException {
        return task.runTaskLaterAsynchronously(plugin, delay);
    }

    @Override
    public BukkitTask runTaskTimer(Plugin plugin, Runnable task, long delay, long period) throws IllegalArgumentException {
        validate(plugin, task);
        return this.ticks.schedule(plugin, _ -> task.run(), true, delay, period);
    }

    @Override
    public void runTaskTimer(Plugin plugin, Consumer<? super BukkitTask> task, long delay, long period) throws IllegalArgumentException {
        validate(plugin, task);
        this.ticks.schedule(plugin, task, true, delay, period);
    }

    @Override
    public BukkitTask runTaskTimer(Plugin plugin, BukkitRunnable task, long delay, long period) throws IllegalArgumentException {
        return task.runTaskTimer(plugin, delay, period);
    }

    @Override
    public BukkitTask runTaskTimerAsynchronously(Plugin plugin, Runnable task, long delay, long period) throws IllegalArgumentException {
        validate(plugin, task);
        return this.ticks.schedule(plugin, _ -> task.run(), false, delay, period);
    }

    @Override
    public void runTaskTimerAsynchronously(Plugin plugin, Consumer<? super BukkitTask> task, long delay, long period) throws IllegalArgumentException {
        validate(plugin, task);
        this.ticks.schedule(plugin, task, false, delay, period);
    }

    @Override
    public BukkitTask runTaskTimerAsynchronously(Plugin plugin, BukkitRunnable task, long delay, long period) throws IllegalArgumentException {
        return task.runTaskTimerAsynchronously(plugin, delay, period);
    }

    @Override
    public Executor getMainThreadExecutor(Plugin plugin) {
        validate(plugin);
        return command -> runTask(plugin, command);
    }

    private static void validate(Plugin plugin) {
        if (plugin == null) throw new IllegalArgumentException("plugin cannot be null");
    }

    private static void validate(Plugin plugin, Object task) {
        validate(plugin);
        if (task == null) throw new IllegalArgumentException("task cannot be null");
    }
}
