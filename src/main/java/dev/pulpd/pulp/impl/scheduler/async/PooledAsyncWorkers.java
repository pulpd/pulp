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
import java.util.function.Consumer;

/**
 * Runs asynchronous tasks on an executor, normally a cached pool that grows with demand.
 *
 * <p>A task that was cancelled before a thread picked it up is not run, and one passed over after
 * shutdown is dropped and logged. A task that runs once is reported as finished when its run ends
 * or when the pool refuses it. One cancelled before a thread picked it up is not reported.
 */
public final class PooledAsyncWorkers implements AsyncWorkers {

    private final ExecutorService pool;
    private final TaskRunner runner;
    private final Logger logger;
    private final Consumer<PulpTask> finished;
    private final Set<PulpWorker> busy = ConcurrentHashMap.newKeySet();

    /**
     * Creates workers on a pool.
     *
     * @param pool runs the tasks; this class shuts it down
     * @param runner runs one task and logs its failure
     * @param logger where a task refused by a pool that was shut down is reported
     * @param finished told when a task that runs once has run or been refused; called from any
     *                 thread
     */
    public PooledAsyncWorkers(ExecutorService pool, TaskRunner runner, Logger logger, Consumer<PulpTask> finished) {
        this.pool = pool;
        this.runner = runner;
        this.logger = logger;
        this.finished = finished;
    }

    @Override
    public void execute(PulpTask task) {
        try {
            this.pool.execute(() -> runOnWorker(task));
        } catch (RejectedExecutionException e) {
            this.logger.warn("Dropped task #{} because the async workers are shut down", task.getTaskId());
            finish(task);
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
            finish(task);
        }
    }

    private void finish(PulpTask task) {
        if (!task.repeats()) this.finished.accept(task);
    }
}
