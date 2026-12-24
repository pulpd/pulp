package dev.pulpd.pulp.impl.scheduler.async;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.bukkit.scheduler.BukkitWorker;

import java.util.List;

/**
 * Runs asynchronous tasks on threads other than the server thread.
 */
public interface AsyncWorkers {

    /**
     * Hands a task to a worker thread, which runs it as soon as one is free.
     *
     * @param task the task to run
     */
    void execute(PulpTask task);

    /**
     * Tells whether a worker is running a task right now.
     *
     * @param taskId the id of the task
     * @return true if at least one run of that task is in progress
     */
    boolean isRunning(int taskId);

    /**
     * Lists the workers that are running a task right now.
     *
     * @return a snapshot of the busy workers
     */
    List<BukkitWorker> active();

    /**
     * Stops accepting tasks and lets the running ones finish.
     */
    void shutdown();
}
