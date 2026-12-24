package dev.pulpd.pulp.impl.scheduler.async;

import dev.pulpd.pulp.impl.scheduler.run.TaskRunner;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.bukkit.scheduler.BukkitWorker;
import org.slf4j.Logger;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

/**
 * Runs asynchronous tasks on an executor, normally a cached pool that grows with demand.
 *
 * <p>A task that was cancelled before a thread picked it up is not run, and one passed over after
 * shutdown is dropped and logged.
 */
public final class PooledAsyncWorkers implements AsyncWorkers {

    private final ExecutorService pool;
    private final TaskRunner runner;
    private final Logger logger;
    private final Set<PulpWorker> busy = ConcurrentHashMap.newKeySet();

    /**
     * Creates workers on a pool.
     *
     * @param pool runs the tasks; this class shuts it down
     * @param runner runs one task and logs its failure
     * @param logger where a task refused by a pool that was shut down is reported
     */
    public PooledAsyncWorkers(ExecutorService pool, TaskRunner runner, Logger logger) {
        this.pool = pool;
        this.runner = runner;
        this.logger = logger;
    }

    @Override
    public void execute(PulpTask task) {
        try {
            this.pool.execute(() -> runOnWorker(task));
        } catch (RejectedExecutionException e) {
            this.logger.warn("Dropped task #{} because the async workers are shut down", task.getTaskId());
        }
    }

    @Override
    public boolean isRunning(int taskId) {
        return this.busy.stream().anyMatch(worker -> worker.taskId() == taskId);
    }

    @Override
    public List<BukkitWorker> active() {
        return List.copyOf(this.busy);
    }

    @Override
    public void shutdown() {
        this.pool.shutdown();
    }

    private void runOnWorker(PulpTask task) {
        if (task.isCancelled()) return;
        PulpWorker worker = new PulpWorker(task.getTaskId(), task.getOwner(), Thread.currentThread());
        this.busy.add(worker);
        try {
            this.runner.run(task);
        } finally {
            this.busy.remove(worker);
        }
    }
}
