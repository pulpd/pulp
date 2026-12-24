package dev.pulpd.pulp.impl.scheduler.run;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;

/**
 * Runs one task on the calling thread so a failing task never stops the thread that runs it.
 */
@FunctionalInterface
public interface TaskRunner {

    /**
     * Runs a task and deals with anything it throws.
     *
     * @param task the task to run
     */
    void run(PulpTask task);
}
