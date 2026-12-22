package dev.pulpd.pulp.impl.scheduler.tick;

import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.task.TaskFactory;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Runs main thread tasks once per server tick.
 *
 * <p>A task that throws is logged and if it repeats still runs again. Tasks of a plugin that was
 * disabled are dropped instead of run.
 *
 * @apiNote {@link #tick()} must be called by one thread only; scheduling may come from any thread.
 */
public final class TickScheduler {

    private final TaskQueue queue;
    private final TaskFactory tasks;
    private final Logger logger;
    private final AtomicLong currentTick = new AtomicLong();

    /**
     * Creates a scheduler at tick 0.
     *
     * @param queue holds the waiting tasks
     * @param tasks builds new tasks
     * @param logger where task failures are logged
     */
    public TickScheduler(TaskQueue queue, TaskFactory tasks, Logger logger) {
        this.queue = queue;
        this.tasks = tasks;
        this.logger = logger;
    }

    /**
     * Schedules a main thread task.
     *
     * @param plugin the owning plugin, which must be enabled
     * @param job what to run
     * @param delay ticks to wait before the first run; negative counts as 0
     * @param period ticks between runs; 0 counts as 1, -1 or any lower value means run once
     * @return the queued task
     * @throws IllegalPluginAccessException if the plugin is disabled
     */
    public PulpTask schedule(Plugin plugin, Runnable job, long delay, long period) {
        if (!plugin.isEnabled())
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        PulpTask task = this.tasks.create(plugin, job, true, this.currentTick.get() + Math.max(delay, 0), normalise(period));
        this.queue.add(task);
        return task;
    }

    /**
     * Advances one tick and runs every task that is due.
     */
    public void tick() {
        long tick = this.currentTick.incrementAndGet();
        this.queue.drain();
        PulpTask task;
        while ((task = this.queue.pollDue(tick)) != null)
            runOne(task, tick);
    }

    private void runOne(PulpTask task, long tick) {
        if (task.getOwner().isEnabled()) execute(task);
        if (task.repeats() && !task.isCancelled() && task.getOwner().isEnabled()) {
            task.advance(tick);
            this.queue.reschedule(task);
        } else this.queue.forget(task);
    }

    private void execute(PulpTask task) {
        try {
            task.run();
        } catch (Throwable t) {
            this.logger.error("Task #{} for {} generated an exception", task.getTaskId(),
                    task.getOwner().getPluginMeta().getDisplayName(), t);
        }
    }

    private static long normalise(long period) {
        if (period == 0) return 1;
        return Math.max(period, PulpTask.NO_REPEATING);
    }
}
