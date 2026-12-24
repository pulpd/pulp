package dev.pulpd.pulp.impl.scheduler.task;

import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Consumer;

/**
 * Builds tasks that take their id from {@link TaskIds} and tell a {@link TaskQueue} when they are
 * cancelled.
 */
public final class IdTaskFactory implements TaskFactory {

    private final TaskIds ids;
    private final TaskQueue queue;

    /**
     * Creates a factory.
     *
     * @param ids gives out the ids
     * @param queue forgets tasks that get cancelled
     */
    public IdTaskFactory(TaskIds ids, TaskQueue queue) {
        this.ids = ids;
        this.queue = queue;
    }

    @Override
    public PulpTask create(Plugin plugin, Consumer<? super BukkitTask> job, boolean sync, long nextRun, long period) {
        return new PulpTask(this.ids.next(), plugin, job, sync, nextRun, period, this.queue::forget);
    }
}
