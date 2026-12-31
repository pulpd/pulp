package dev.pulpd.pulp.impl.scheduler.queue;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TaskQueueTest {

    @Mock
    private Plugin plugin;

    @Mock
    private Plugin other;

    @Mock
    private Consumer<BukkitTask> job;

    private TaskQueue queue;

    @BeforeEach
    void setUp() {
        this.queue = new TaskQueue();
    }

    private PulpTask task(int id, Plugin owner, long nextRun) {
        return new PulpTask(id, owner, this.job, true, nextRun, PulpTask.NO_REPEATING, this.queue::forget);
    }

    private void drained(PulpTask... tasks) {
        for (PulpTask task : tasks) this.queue.add(task);
        this.queue.drain();
    }

    @Test
    void addedTaskIsNotDueBeforeDrain() {
        this.queue.add(task(1, this.plugin, 0));

        PulpTask due = this.queue.pollDue(10);

        assertNull(due);
    }

    @Test
    void addedTaskIsDueAfterDrain() {
        PulpTask task = task(1, this.plugin, 0);
        drained(task);

        PulpTask due = this.queue.pollDue(10);

        assertSame(task, due);
    }

    @Test
    void earlierTaskComesOutFirst() {
        PulpTask later = task(1, this.plugin, 2);
        PulpTask earlier = task(2, this.plugin, 1);
        drained(later, earlier);

        List<PulpTask> due = List.of(this.queue.pollDue(5), this.queue.pollDue(5));

        assertEquals(List.of(earlier, later), due);
    }

    @Test
    void tasksDueTogetherComeOutById() {
        PulpTask second = task(2, this.plugin, 1);
        PulpTask first = task(1, this.plugin, 1);
        drained(second, first);

        List<PulpTask> due = List.of(this.queue.pollDue(5), this.queue.pollDue(5));

        assertEquals(List.of(first, second), due);
    }

    @Test
    void polledTaskIsTakenOut() {
        drained(task(1, this.plugin, 0));
        this.queue.pollDue(0);

        PulpTask due = this.queue.pollDue(0);

        assertNull(due);
    }

    @Test
    void taskIsNotDueBeforeItsTick() {
        drained(task(1, this.plugin, 5));

        PulpTask due = this.queue.pollDue(4);

        assertNull(due);
    }

    @Test
    void taskIsDueOnItsTick() {
        PulpTask task = task(1, this.plugin, 5);
        drained(task);

        PulpTask due = this.queue.pollDue(5);

        assertSame(task, due);
    }

    @Test
    void cancelledTaskIsSkipped() {
        PulpTask cancelled = task(1, this.plugin, 0);
        PulpTask next = task(2, this.plugin, 0);
        drained(cancelled, next);
        cancelled.cancel();

        PulpTask due = this.queue.pollDue(0);

        assertSame(next, due);
    }

    @Test
    void rescheduledTaskComesBack() {
        PulpTask task = task(1, this.plugin, 0);
        drained(task);
        this.queue.pollDue(0);
        this.queue.reschedule(task);

        PulpTask due = this.queue.pollDue(0);

        assertSame(task, due);
    }

    @Test
    void cancelByIdCancelsThatTask() {
        PulpTask task = task(1, this.plugin, 0);
        this.queue.add(task);

        this.queue.cancel(1);

        assertTrue(task.isCancelled());
    }

    @Test
    void cancelByIdStopsTrackingTheTask() {
        this.queue.add(task(1, this.plugin, 0));
        this.queue.cancel(1);

        boolean queued = this.queue.isQueued(1);

        assertFalse(queued);
    }

    @Test
    void cancelByIdDoesNotCancelOtherTasks() {
        PulpTask kept = task(2, this.plugin, 0);
        this.queue.add(task(1, this.plugin, 0));
        this.queue.add(kept);
        this.queue.cancel(1);

        boolean cancelled = kept.isCancelled();

        assertFalse(cancelled);
    }

    @Test
    void cancelByIdLeavesOtherTasks() {
        PulpTask kept = task(2, this.plugin, 0);
        this.queue.add(task(1, this.plugin, 0));
        this.queue.add(kept);
        this.queue.cancel(1);

        boolean queued = this.queue.isQueued(2);

        assertTrue(queued);
    }

    @Test
    void cancelByUnknownIdDoesNothing() {
        PulpTask task = task(1, this.plugin, 0);
        this.queue.add(task);

        this.queue.cancel(99);

        assertFalse(task.isCancelled());
    }

    @Test
    void cancelAllCancelsTheOwnersTasks() {
        PulpTask first = task(1, this.plugin, 0);
        PulpTask second = task(2, this.plugin, 0);
        this.queue.add(first);
        this.queue.add(second);

        this.queue.cancelAll(this.plugin);

        assertTrue(first.isCancelled());
        assertTrue(second.isCancelled());
    }

    @Test
    void cancelAllLeavesOtherPluginsTasks() {
        PulpTask theirs = task(1, this.other, 0);
        this.queue.add(theirs);

        this.queue.cancelAll(this.plugin);

        assertFalse(theirs.isCancelled());
    }

    @Test
    void forgetStopsTracking() {
        PulpTask task = task(1, this.plugin, 0);
        this.queue.add(task);
        this.queue.forget(task);

        boolean queued = this.queue.isQueued(1);

        assertFalse(queued);
    }

    @Test
    void snapshotListsLiveTasksById() {
        PulpTask second = task(17, this.plugin, 0);
        PulpTask first = task(2, this.plugin, 0);
        this.queue.add(second);
        this.queue.add(first);

        List<PulpTask> snapshot = this.queue.snapshot();

        assertEquals(List.of(first, second), snapshot);
    }
}
