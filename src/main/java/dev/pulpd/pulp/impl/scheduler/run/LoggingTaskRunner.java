package dev.pulpd.pulp.impl.scheduler.run;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.slf4j.Logger;

/**
 * Runs a task and logs whatever it throws so the task can run again on its next period.
 */
public final class LoggingTaskRunner implements TaskRunner {

    private final Logger logger;

    /**
     * Creates a runner.
     *
     * @param logger where task failures are logged
     */
    public LoggingTaskRunner(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void run(PulpTask task) {
        try {
            task.run();
        } catch (Throwable throwable) {
            this.logger.error("Task #{} for {} generated an exception", task.getTaskId(),
                    task.getOwner().getPluginMeta().getDisplayName(), throwable);
        }
    }
}
