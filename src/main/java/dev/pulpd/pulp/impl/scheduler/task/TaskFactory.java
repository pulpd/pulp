package dev.pulpd.pulp.impl.scheduler.task;

import org.bukkit.plugin.Plugin;

/**
 * Builds tasks.
 */
@FunctionalInterface
public interface TaskFactory {

    /**
     * Makes a task with a fresh id.
     *
     * @param plugin the owning plugin
     * @param job what to run
     * @param sync true if it runs on the main thread
     * @param nextRun the tick of its first run
     * @param period ticks between runs, or {@link PulpTask#NO_REPEATING}
     * @return the new task
     */
    PulpTask create(Plugin plugin, Runnable job, boolean sync, long nextRun, long period);
}
