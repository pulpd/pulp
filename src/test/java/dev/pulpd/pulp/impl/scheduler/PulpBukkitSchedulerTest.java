package dev.pulpd.pulp.impl.scheduler;

import dev.pulpd.pulp.impl.scheduler.async.AsyncWorkers;
import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import dev.pulpd.pulp.impl.scheduler.tick.TickScheduler;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PulpBukkitSchedulerTest {

    @Mock
    private TickScheduler ticks;

    @Mock
    private TaskQueue queue;

    @Mock
    private AsyncWorkers workers;

    @Mock
    private Plugin plugin;

    @Mock
    private Runnable job;

    @Mock
    private Consumer<BukkitTask> consumer;

    @Mock
    private PulpTask task;

    @Mock
    private BukkitRunnable runnable;

    private PulpBukkitScheduler scheduler;

    @BeforeEach
    void setUp() {
        this.scheduler = new PulpBukkitScheduler(this.ticks, this.queue, this.workers);
    }

    private ArgumentCaptor<Consumer<? super BukkitTask>> capturing(boolean sync, long delay, long period) {
        ArgumentCaptor<Consumer<? super BukkitTask>> captor = ArgumentCaptor.captor();
        when(this.ticks.schedule(eq(this.plugin), captor.capture(), eq(sync), eq(delay), eq(period))).thenReturn(this.task);
        return captor;
    }

    @Test
    void runTaskSchedulesOnceOnTheNextTick() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(0L), eq(-1L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTask(this.plugin, this.job);

        assertSame(this.task, scheduled);
    }

    @Test
    void runTaskRunsTheJobWhenTheTaskFires() {
        ArgumentCaptor<Consumer<? super BukkitTask>> captor = capturing(true, 0, -1);
        this.scheduler.runTask(this.plugin, this.job);

        captor.getValue().accept(this.task);

        verify(this.job).run();
    }

    @Test
    void runTaskLaterPassesTheDelay() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(20L), eq(-1L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskLater(this.plugin, this.job, 20L);

        assertSame(this.task, scheduled);
    }

    @Test
    void runTaskTimerPassesDelayAndPeriod() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(5L), eq(10L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskTimer(this.plugin, this.job, 5L, 10L);

        assertSame(this.task, scheduled);
    }

    @Test
    void asynchronousFormsScheduleOffTheServerThread() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(2L), eq(3L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskTimerAsynchronously(this.plugin, this.job, 2L, 3L);

        assertSame(this.task, scheduled);
    }

    @Test
    void asynchronousFormsRunTheJobWhenTheTaskFires() {
        ArgumentCaptor<Consumer<? super BukkitTask>> captor = capturing(false, 2, 3);
        this.scheduler.runTaskTimerAsynchronously(this.plugin, this.job, 2L, 3L);

        captor.getValue().accept(this.task);

        verify(this.job).run();
    }

    @Test
    void asynchronousLaterFormUsesAOnceOnlyPeriod() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(7L), eq(-1L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskLaterAsynchronously(this.plugin, this.job, 7L);

        assertSame(this.task, scheduled);
    }

    @Test
    void asynchronousImmediateFormUsesAOnceOnlyPeriod() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(0L), eq(-1L))).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskAsynchronously(this.plugin, this.job);

        assertSame(this.task, scheduled);
    }

    @Test
    void consumerFormsHandOverTheConsumerItself() {
        this.scheduler.runTaskTimer(this.plugin, this.consumer, 1L, 2L);

        verify(this.ticks).schedule(this.plugin, this.consumer, true, 1L, 2L);
    }

    @Test
    void asynchronousTimerConsumerFormHandsOverTheConsumer() {
        this.scheduler.runTaskTimerAsynchronously(this.plugin, this.consumer, 3L, 4L);

        verify(this.ticks).schedule(this.plugin, this.consumer, false, 3L, 4L);
    }

    @Test
    void immediateConsumerFormHandsOverTheConsumer() {
        this.scheduler.runTask(this.plugin, this.consumer);

        verify(this.ticks).schedule(this.plugin, this.consumer, true, 0L, -1L);
    }

    @Test
    void laterConsumerFormHandsOverTheConsumer() {
        this.scheduler.runTaskLater(this.plugin, this.consumer, 6L);

        verify(this.ticks).schedule(this.plugin, this.consumer, true, 6L, -1L);
    }

    @Test
    void asynchronousConsumerFormHandsOverTheConsumer() {
        this.scheduler.runTaskAsynchronously(this.plugin, this.consumer);

        verify(this.ticks).schedule(this.plugin, this.consumer, false, 0L, -1L);
    }

    @Test
    void asynchronousLaterConsumerFormHandsOverTheConsumer() {
        this.scheduler.runTaskLaterAsynchronously(this.plugin, this.consumer, 8L);

        verify(this.ticks).schedule(this.plugin, this.consumer, false, 8L, -1L);
    }

    @Test
    void bukkitRunnableSchedulesItself() {
        when(this.runnable.runTask(this.plugin)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTask(this.plugin, this.runnable);

        assertSame(this.task, scheduled);
    }

    @Test
    void bukkitRunnableSchedulesItselfAsynchronously() {
        when(this.runnable.runTaskAsynchronously(this.plugin)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskAsynchronously(this.plugin, this.runnable);

        assertSame(this.task, scheduled);
    }

    @Test
    void bukkitRunnableSchedulesItselfLater() {
        when(this.runnable.runTaskLater(this.plugin, 1L)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskLater(this.plugin, this.runnable, 1L);

        assertSame(this.task, scheduled);
    }

    @Test
    void bukkitRunnableSchedulesItselfLaterAsynchronously() {
        when(this.runnable.runTaskLaterAsynchronously(this.plugin, 2L)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskLaterAsynchronously(this.plugin, this.runnable, 2L);

        assertSame(this.task, scheduled);
    }

    @Test
    void bukkitRunnableSchedulesItselfOnATimer() {
        when(this.runnable.runTaskTimer(this.plugin, 3L, 4L)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskTimer(this.plugin, this.runnable, 3L, 4L);

        assertSame(this.task, scheduled);
    }

    @Test
    void bukkitRunnableSchedulesItselfOnAnAsynchronousTimer() {
        when(this.runnable.runTaskTimerAsynchronously(this.plugin, 5L, 6L)).thenReturn(this.task);

        BukkitTask scheduled = this.scheduler.runTaskTimerAsynchronously(this.plugin, this.runnable, 5L, 6L);

        assertSame(this.task, scheduled);
    }

    @Test
    void legacyMethodsReturnTheTaskId() {
        when(this.task.getTaskId()).thenReturn(12);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(4L), eq(-1L))).thenReturn(this.task);

        int id = this.scheduler.scheduleSyncDelayedTask(this.plugin, this.job, 4L);

        assertEquals(12, id);
    }

    @Test
    void legacySyncDelayedFormRunsOnceOnTheNextTick() {
        when(this.task.getTaskId()).thenReturn(1);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(0L), eq(-1L))).thenReturn(this.task);

        int id = this.scheduler.scheduleSyncDelayedTask(this.plugin, this.job);

        assertEquals(1, id);
    }

    @Test
    void legacySyncRepeatingFormPassesDelayAndPeriod() {
        when(this.task.getTaskId()).thenReturn(1);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(1L), eq(2L))).thenReturn(this.task);

        int id = this.scheduler.scheduleSyncRepeatingTask(this.plugin, this.job, 1L, 2L);

        assertEquals(1, id);
    }

    @Test
    void legacyAsyncFormRunsOnceOnTheNextTick() {
        when(this.task.getTaskId()).thenReturn(1);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(0L), eq(-1L))).thenReturn(this.task);

        int id = this.scheduler.scheduleAsyncDelayedTask(this.plugin, this.job);

        assertEquals(1, id);
    }

    @Test
    void legacyAsyncDelayedFormPassesTheDelay() {
        when(this.task.getTaskId()).thenReturn(1);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(3L), eq(-1L))).thenReturn(this.task);

        int id = this.scheduler.scheduleAsyncDelayedTask(this.plugin, this.job, 3L);

        assertEquals(1, id);
    }

    @Test
    void legacyAsyncRepeatingFormPassesDelayAndPeriod() {
        when(this.task.getTaskId()).thenReturn(1);
        when(this.ticks.schedule(eq(this.plugin), any(), eq(false), eq(4L), eq(5L))).thenReturn(this.task);

        int id = this.scheduler.scheduleAsyncRepeatingTask(this.plugin, this.job, 4L, 5L);

        assertEquals(1, id);
    }

    @Test
    void legacyImmediateBukkitRunnableFormIsRefused() {
        assertThrows(UnsupportedOperationException.class, () -> this.scheduler.scheduleSyncDelayedTask(this.plugin, this.runnable));
    }

    @Test
    void legacyDelayedBukkitRunnableFormIsRefused() {
        assertThrows(UnsupportedOperationException.class, () -> this.scheduler.scheduleSyncDelayedTask(this.plugin, this.runnable, 2L));
    }

    @Test
    void legacyRepeatingBukkitRunnableFormIsRefused() {
        assertThrows(UnsupportedOperationException.class, () -> this.scheduler.scheduleSyncRepeatingTask(this.plugin, this.runnable, 3L, 4L));
    }

    @Test
    void callSyncMethodReturnsAnUnfinishedFuture() {
        Future<String> future = this.scheduler.callSyncMethod(this.plugin, () -> "done");

        assertFalse(future.isDone());
    }

    @Test
    void callSyncMethodCompletesTheFutureWhenTheTaskRuns() throws Exception {
        ArgumentCaptor<Consumer<? super BukkitTask>> captor = capturing(true, 0, -1);
        Future<String> future = this.scheduler.callSyncMethod(this.plugin, () -> "done");

        captor.getValue().accept(this.task);

        assertEquals("done", future.get());
    }

    @Test
    void cancelTaskIgnoresAZeroId() {
        this.scheduler.cancelTask(0);

        verifyNoInteractions(this.queue);
    }

    @Test
    void cancelTaskIgnoresNegativeIds() {
        this.scheduler.cancelTask(-3);

        verifyNoInteractions(this.queue);
    }

    @Test
    void cancelTaskCancelsTheTaskWithThatId() {
        this.scheduler.cancelTask(6);

        verify(this.queue).cancel(6);
    }

    @Test
    void cancelTasksCancelsEveryTaskOfThePlugin() {
        this.scheduler.cancelTasks(this.plugin);

        verify(this.queue).cancelAll(this.plugin);
    }

    @Test
    void queuedQuestionsAreAnswered() {
        when(this.queue.isQueued(2)).thenReturn(true);

        boolean queued = this.scheduler.isQueued(2);

        assertTrue(queued);
    }

    @Test
    void idsBelowOneAreNeverQueued() {
        boolean queued = this.scheduler.isQueued(0);

        assertFalse(queued);
    }

    @Test
    void taskRunningOnAWorkerIsCurrentlyRunning() {
        when(this.ticks.isRunning(3)).thenReturn(false);
        when(this.workers.isRunning(3)).thenReturn(true);

        boolean running = this.scheduler.isCurrentlyRunning(3);

        assertTrue(running);
    }

    @Test
    void taskRunningOnTheTickingThreadIsCurrentlyRunning() {
        when(this.ticks.isRunning(3)).thenReturn(true);

        boolean running = this.scheduler.isCurrentlyRunning(3);

        assertTrue(running);
    }

    @Test
    void listsPendingTasks() {
        when(this.queue.snapshot()).thenReturn(List.of(this.task));

        List<BukkitTask> pending = this.scheduler.getPendingTasks();

        assertEquals(List.of(this.task), pending);
    }

    @Test
    void listsActiveWorkers() {
        BukkitWorker worker = mock(BukkitWorker.class);
        when(this.workers.active()).thenReturn(List.of(worker));

        List<BukkitWorker> active = this.scheduler.getActiveWorkers();

        assertEquals(List.of(worker), active);
    }

    @Test
    void mainThreadExecutorSchedulesEachCommandAsATask() {
        when(this.ticks.schedule(eq(this.plugin), any(), eq(true), eq(0L), eq(-1L))).thenReturn(this.task);

        this.scheduler.getMainThreadExecutor(this.plugin).execute(this.job);

        verify(this.ticks).schedule(eq(this.plugin), any(), eq(true), eq(0L), eq(-1L));
    }

    @Test
    void mainThreadExecutorRunsTheCommandWhenTheTaskFires() {
        ArgumentCaptor<Consumer<? super BukkitTask>> captor = capturing(true, 0, -1);
        this.scheduler.getMainThreadExecutor(this.plugin).execute(this.job);

        captor.getValue().accept(this.task);

        verify(this.job).run();
    }

    @Test
    void nullPluginIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.runTask(null, this.job));

        verifyNoInteractions(this.ticks);
    }

    @Test
    void nullTaskIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.runTask(this.plugin, (Runnable) null));

        verifyNoInteractions(this.ticks);
    }

    @Test
    void cancellingTheTasksOfANullPluginIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.cancelTasks(null));
    }

    @Test
    void mainThreadExecutorForANullPluginIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.getMainThreadExecutor(null));
    }
}
