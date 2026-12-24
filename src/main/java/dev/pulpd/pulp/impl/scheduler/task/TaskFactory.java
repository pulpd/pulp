package dev.pulpd.pulp.impl.scheduler.task;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Consumer;

/**
 * Builds tasks.
 */
@FunctionalInterface
public interface TaskFactory {

    /**
     * Makes a task with a fresh id.
     *
     * @param plugin the owning plugin
     * @param job what to run, handed the task when it runs
     * @param sync true if it runs on the main thread
     * @param nextRun the tick of its first run
     * @param period ticks between runs, or {@link PulpTask#NO_REPEATING}
     * @return the new task
     */
    PulpTask create(Plugin plugin, Consumer<? super BukkitTask> job, boolean sync, long nextRun, long period);
}
