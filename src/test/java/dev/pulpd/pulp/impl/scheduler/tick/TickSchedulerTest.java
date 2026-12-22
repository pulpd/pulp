package dev.pulpd.pulp.impl.scheduler.tick;

import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.task.TaskFactory;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TickSchedulerTest {

    @Mock
    private TaskQueue queue;

    @Mock
    private TaskFactory tasks;

    @Mock
    private Logger logger;

    @Mock
    private Plugin plugin;

    @Mock
    private PluginMeta meta;

    @Mock
    private Runnable job;

    @Mock
    private PulpTask task;

    private TickScheduler scheduler;

    @BeforeEach
    void setUp() {
        this.scheduler = new TickScheduler(this.queue, this.tasks, this.logger);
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
    void scheduleQueuesAndReturnsTheTask() {
        accepts(3, PulpTask.NO_REPEATING);

        PulpTask scheduled = this.scheduler.schedule(this.plugin, this.job, 3, PulpTask.NO_REPEATING);

        assertSame(this.task, scheduled);
        verify(this.queue).add(this.task);
    }

    @Test
    void delayCountsFromTheCurrentTick() {
        when(this.queue.pollDue(1)).thenReturn(null);
        accepts(4, PulpTask.NO_REPEATING);

        this.scheduler.tick();
        this.scheduler.schedule(this.plugin, this.job, 3, PulpTask.NO_REPEATING);

        verify(this.queue).add(this.task);
    }

    @Test
    void negativeDelayCountsAsZero() {
        accepts(0, PulpTask.NO_REPEATING);

        this.scheduler.schedule(this.plugin, this.job, -5, PulpTask.NO_REPEATING);

        verify(this.queue).add(this.task);
    }

    @Test
    void zeroPeriodCountsAsOne() {
        accepts(0, 1);

        this.scheduler.schedule(this.plugin, this.job, 0, 0);

        verify(this.queue).add(this.task);
    }

    @Test
    void periodBelowMinusOneMeansOnce() {
        accepts(0, PulpTask.NO_REPEATING);

        this.scheduler.schedule(this.plugin, this.job, 0, -9);

        verify(this.queue).add(this.task);
    }

    @Test
    void disabledPluginCannotSchedule() {
        when(this.plugin.isEnabled()).thenReturn(false);

        assertThrows(IllegalPluginAccessException.class,
                () -> this.scheduler.schedule(this.plugin, this.job, 0, PulpTask.NO_REPEATING));

        verifyNoInteractions(this.tasks, this.queue);
    }

    @Test
    void tickDrainsThenRunsDueTasksAndForgetsOneShots() {
        dueOnFirstTick(true);
        when(this.task.repeats()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.queue, this.task);
        order.verify(this.queue).drain();
        order.verify(this.task).run();
        order.verify(this.queue).forget(this.task);
    }

    @Test
    void repeatingTaskIsAdvancedAndRescheduled() {
        dueOnFirstTick(true);
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        InOrder order = inOrder(this.queue, this.task);
        order.verify(this.task).advance(1);
        order.verify(this.queue).reschedule(this.task);
    }

    @Test
    void throwingTaskIsLoggedAndStillRepeats() {
        RuntimeException failure = new RuntimeException("boom");
        dueOnFirstTick(true);
        when(this.task.getTaskId()).thenReturn(4);
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Demo v1");
        doThrow(failure).when(this.task).run();
        when(this.task.repeats()).thenReturn(true);
        when(this.task.isCancelled()).thenReturn(false);

        this.scheduler.tick();

        verify(this.logger).error("Task #{} for {} generated an exception", 4, "Demo v1", failure);
        verify(this.queue).reschedule(this.task);
    }

    @Test
    void cancelledRepeatingTaskIsForgotten() {
        dueOnFirstTick(true);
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

        verify(this.task, never()).run();
        verify(this.queue).forget(this.task);
    }

    @Test
    void secondTickUsesTickTwo() {
        when(this.queue.pollDue(anyLong())).thenReturn(null);

        this.scheduler.tick();
        this.scheduler.tick();

        verify(this.queue).pollDue(2);
    }
}
