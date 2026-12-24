package dev.pulpd.pulp.impl.scheduler.async;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitWorker;

/**
 * One run of an asynchronous task on a worker thread.
 *
 * @param taskId the id of the task being run
 * @param owner the plugin that owns the task
 * @param thread the thread running it
 */
public record PulpWorker(int taskId, Plugin owner, Thread thread) implements BukkitWorker {

    @Override
    public int getTaskId() {
        return this.taskId;
    }

    @Override
    public Plugin getOwner() {
        return this.owner;
    }

    @Override
    public Thread getThread() {
        return this.thread;
    }
}
