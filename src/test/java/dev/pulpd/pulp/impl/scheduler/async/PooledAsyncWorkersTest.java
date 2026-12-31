package dev.pulpd.pulp.impl.scheduler.async;

import dev.pulpd.pulp.impl.scheduler.run.TaskRunner;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitWorker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PooledAsyncWorkersTest {

    @Mock
    private ExecutorService pool;

    @Mock
    private TaskRunner runner;

    @Mock
    private Logger logger;

    @Mock
    private PulpTask task;

    @Mock
    private Consumer<PulpTask> finished;

    @Mock
    private Plugin plugin;

    private PooledAsyncWorkers workers;

    @BeforeEach
    void setUp() {
        this.workers = new PooledAsyncWorkers(this.pool, this.runner, this.logger, this.finished);
    }

    private void poolRunsJobs() {
        doAnswer(call -> {
            call.<Runnable>getArgument(0).run();
            return null;
        }).when(this.pool).execute(any());
    }

    private void taskIsLive() {
        when(this.task.isCancelled()).thenReturn(false);
        when(this.task.getTaskId()).thenReturn(3);
        when(this.task.getOwner()).thenReturn(this.plugin);
        when(this.task.repeats()).thenReturn(false);
    }

    private void whileRunning(Runnable check) {
        doAnswer(call -> {
            check.run();
            return null;
        }).when(this.runner).run(this.task);
    }

    @Test
    void executeHandsTheTaskToThePool() {
        poolRunsJobs();
        taskIsLive();

        this.workers.execute(this.task);

        verify(this.runner).run(this.task);
    }

    @Test
    void cancelledTaskIsNotRun() {
        poolRunsJobs();
        when(this.task.isCancelled()).thenReturn(true);

        this.workers.execute(this.task);

        verifyNoInteractions(this.runner);
    }

    @Test
    void onlyTheRunningTaskIsReportedAsRunning() {
        List<Boolean> running = new ArrayList<>();
        poolRunsJobs();
        taskIsLive();
        whileRunning(() -> running.addAll(List.of(this.workers.isRunning(3), this.workers.isRunning(4))));

        this.workers.execute(this.task);

        assertEquals(List.of(true, false), running);
    }

    @Test
    void activeListsTheBusyWorker() {
        List<BukkitWorker> active = new ArrayList<>();
        poolRunsJobs();
        taskIsLive();
        whileRunning(() -> active.addAll(this.workers.active()));

        this.workers.execute(this.task);

        assertEquals(List.of(new PulpWorker(3, this.plugin, Thread.currentThread())), active);
    }

    @Test
    void workerIsFreedWhenTheTaskEnds() {
        poolRunsJobs();
        taskIsLive();
        this.workers.execute(this.task);

        boolean running = this.workers.isRunning(3);

        assertFalse(running);
    }

    @Test
    void noWorkerIsActiveWhenTheTaskEnds() {
        poolRunsJobs();
        taskIsLive();
        this.workers.execute(this.task);

        boolean idle = this.workers.active().isEmpty();

        assertTrue(idle);
    }

    @Test
    void workerIsFreedWhenTheRunnerThrows() {
        poolRunsJobs();
        taskIsLive();
        doThrow(new IllegalStateException()).when(this.runner).run(this.task);

        assertThrows(IllegalStateException.class, () -> this.workers.execute(this.task));

        boolean running = this.workers.isRunning(3);

        assertFalse(running);
    }

    @Test
    void shutdownShutsThePoolDown() {
        this.workers.shutdown();

        verify(this.pool).shutdown();
    }

    @Test
    void taskRefusedByAShutDownPoolIsDroppedAndLogged() {
        when(this.task.getTaskId()).thenReturn(8);
        when(this.task.repeats()).thenReturn(false);
        doThrow(new RejectedExecutionException()).when(this.pool).execute(any());

        this.workers.execute(this.task);

        verify(this.logger).warn("Dropped task #{} because the async workers are shut down", 8);
    }

    @Test
    void oneOffTaskIsFinishedWhenItsRunEnds() {
        poolRunsJobs();
        taskIsLive();

        this.workers.execute(this.task);

        verify(this.finished).accept(this.task);
    }

    @Test
    void oneOffTaskIsNotFinishedWhileItWaitsForAThread() {
        this.workers.execute(this.task);

        verifyNoInteractions(this.finished);
    }

    @Test
    void repeatingTaskIsNotFinishedWhenARunEnds() {
        poolRunsJobs();
        when(this.task.isCancelled()).thenReturn(false);
        when(this.task.getTaskId()).thenReturn(3);
        when(this.task.getOwner()).thenReturn(this.plugin);
        when(this.task.repeats()).thenReturn(true);

        this.workers.execute(this.task);

        verifyNoInteractions(this.finished);
    }

    @Test
    void refusedOneOffTaskIsFinished() {
        when(this.task.getTaskId()).thenReturn(8);
        when(this.task.repeats()).thenReturn(false);
        doThrow(new RejectedExecutionException()).when(this.pool).execute(any());

        this.workers.execute(this.task);

        verify(this.finished).accept(this.task);
    }
}
