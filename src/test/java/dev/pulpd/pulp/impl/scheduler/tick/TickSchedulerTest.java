package dev.pulpd.pulp.impl.scheduler.tick;

import dev.pulpd.pulp.impl.scheduler.async.AsyncWorkers;
import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.run.TaskRunner;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.task.TaskFactory;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TickSchedulerTest {

    @Mock
    private TaskQueue queue;

    @Mock
    private TaskFactory tasks;

    @Mock
    private TaskRunner runner;

    @Mock
    private AsyncWorkers workers;

    @Mock
    private Plugin plugin;

    @Mock
    private Consumer<BukkitTask> job;

    @Mock
    private PulpTask task;

    private TickScheduler scheduler;

    @BeforeEach
    void setUp() {
        this.scheduler = new TickScheduler(this.queue, this.tasks, this.runner, this.workers);
    }

    private void accepts(long nextRun, long period) {
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.tasks.create(this.plugin, this.job, true, nextRun, period)).thenReturn(this.task);
    }

    private void dueOnFirstTick(boolean enabled) {
        when(this.queue.pollDue(1)).thenReturn(this.task, (PulpTask) null);
        when(this.task.getOwner()).thenReturn(this.plugin);
        when(this.plugin.isEnabled()).thenReturn(enabled);
    }

    @Test
    void scheduleReturnsTheNewTask() {
        accepts(3, PulpTask.NO_REPEATING);

        PulpTask scheduled = this.scheduler.schedule(this.plugin, this.job, true, 3, PulpTask.NO_REPEATING);

        assertSame(this.task, scheduled);
    }

    @Test
    void scheduleQueuesTheNewTask() {
        accepts(3, PulpTask.NO_REPEATING);

        this.scheduler.schedule(this.plugin, this.job, true, 3, PulpTask.NO_REPEATING);

        verify(this.queue).add(this.task);
    }

    @Test
    void delayCountsFromTheCurrentTick() {
        when(this.queue.pollDue(1)).thenReturn(null);
        accepts(4, PulpTask.NO_REPEATING);
        this.scheduler.tick();

        this.scheduler.schedule(this.plugin, this.job, true, 3, PulpTask.NO_REPEATING);

        verify(this.queue).add(this.task);
    }

    @Test
    void negativeDelayCountsAsZero() {
        accepts(0, PulpTask.NO_REPEATING);

        this.scheduler.schedule(this.plugin, this.job, true, -5, PulpTask.NO_REPEATING);

        verify(this.queue).add(this.task);
    }

    @Test
    void zeroPeriodCountsAsOne() {
        accepts(0, 1);

        this.scheduler.schedule(this.plugin, this.job, true, 0, 0);

        verify(this.queue).add(this.task);
    }

    @Test
    void periodBelowMinusOneMeansOnce() {
        accepts(0, PulpTask.NO_REPEATING);

        this.scheduler.schedule(this.plugin, this.job, true, 0, -9);

        verify(this.queue).add(this.task);
    }

    @Test
    void disabledPluginCannotSchedule() {
        when(this.plugin.isEnabled()).thenReturn(false);

        assertThrows(IllegalPluginAccessException.class,
                () -> this.scheduler.schedule(this.plugin, this.job, true, 0, PulpTask.NO_REPEATING));

        verifyNoInteractions(this.tasks, this.queue);
    }

    @Test
    void tickDrainsBeforeRunningDueTasks() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.queue, this.runner);
        order.verify(this.queue).drain();
        order.verify(this.runner).run(this.task);
    }

    @Test
    void tickForgetsAOneShotTaskAfterRunningIt() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.runner, this.queue);
        order.verify(this.runner).run(this.task);
        order.verify(this.queue).forget(this.task);
    }

    @Test
    void repeatingTaskIsAdvancedAndRescheduled() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.queue, this.task);
        order.verify(this.task).advance(1);
        order.verify(this.queue).reschedule(this.task);
    }

    @Test
    void asynchronousTaskGoesToTheWorkers() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(false);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        verify(this.workers).execute(this.task);
        verifyNoInteractions(this.runner);
    }

    @Test
    void repeatingAsynchronousTaskIsRescheduled() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(false);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        verify(this.queue).reschedule(this.task);
    }

    @Test
    void asynchronousTaskIsAcceptedWhenScheduled() {
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.tasks.create(this.plugin, this.job, false, 0, PulpTask.NO_REPEATING)).thenReturn(this.task);

        PulpTask scheduled = this.scheduler.schedule(this.plugin, this.job, false, 0, PulpTask.NO_REPEATING);

        assertSame(this.task, scheduled);
    }

    @Test
    void cancelledRepeatingTaskIsForgotten() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(true);

        this.scheduler.tick();

        verify(this.queue, never()).reschedule(this.task);
        verify(this.queue).forget(this.task);
    }

    @Test
    void taskOfDisabledPluginIsDroppedWithoutRunning() {
        dueOnFirstTick(false);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        verifyNoInteractions(this.runner, this.workers);
        verify(this.queue).forget(this.task);
    }

    @Test
    void secondTickUsesTickTwo() {
        when(this.queue.pollDue(anyLong())).thenReturn(null);
        this.scheduler.tick();

        this.scheduler.tick();

        verify(this.queue).pollDue(2);
    }

    @Test
    void oneOffAsynchronousTaskStaysTrackedAfterItIsHandedOver() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(false);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        verify(this.queue, never()).forget(this.task);
    }

    @Test
    void oneOffAsynchronousTaskOfADisabledPluginIsForgottenWithoutReachingAWorker() {
        dueOnFirstTick(false);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        verifyNoInteractions(this.workers);
        verify(this.queue).forget(this.task);
    }

    @Test
    void tasksAddedWhileOneRunsAreTakenInBeforeTheNextOne() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.runner, this.queue);
        order.verify(this.runner).run(this.task);
        order.verify(this.queue).drain();
        order.verify(this.queue).pollDue(1);
    }

    @Test
    void synchronousTaskIsRunningOnlyByItsOwnIdWhileItRuns() {
        List<Boolean> running = new ArrayList<>();
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(false);
        when(this.task.getTaskId()).thenReturn(3);
        doAnswer(_ -> {
            running.add(this.scheduler.isRunning(3));
            running.add(this.scheduler.isRunning(4));
            return null;
        }).when(this.runner).run(this.task);

        this.scheduler.tick();

        assertEquals(List.of(true, false), running);
    }

    @Test
    void synchronousTaskIsNoLongerRunningOnceItsRunEnds() {
        dueOnFirstTick(true);
        when(this.task.isSync()).thenReturn(true);
        when(this.task.repeats()).thenReturn(false);
        when(this.task.getTaskId()).thenReturn(3);
        doAnswer(_ -> {
            this.scheduler.isRunning(3);
            return null;
        }).when(this.runner).run(this.task);
        this.scheduler.tick();

        boolean running = this.scheduler.isRunning(3);

        assertFalse(running);
    }
}
