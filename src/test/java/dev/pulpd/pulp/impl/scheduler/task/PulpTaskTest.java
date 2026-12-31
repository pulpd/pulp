package dev.pulpd.pulp.impl.scheduler.task;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PulpTaskTest {

    @Mock
    private Plugin plugin;

    @Mock
    private Consumer<BukkitTask> job;

    @Mock
    private Consumer<PulpTask> onCancel;

    private PulpTask task(int id, long nextRun, long period) {
        return new PulpTask(id, this.plugin, this.job, true, nextRun, period, this.onCancel);
    }

    @Test
    void exposesItsIdentity() {
        PulpTask task = task(7, 3, PulpTask.NO_REPEATING);

        assertEquals(7, task.getTaskId());
        assertSame(this.plugin, task.getOwner());
        assertTrue(task.isSync());
        assertFalse(task.isCancelled());
        assertEquals(3, task.nextRun());
    }

    @Test
    void runRunsTheJob() {
        PulpTask task = task(1, 0, PulpTask.NO_REPEATING);

        task.run();

        verify(this.job).accept(task);
    }

    @Test
    void cancelFlagsTheTask() {
        PulpTask task = task(1, 0, PulpTask.NO_REPEATING);
        task.cancel();

        boolean cancelled = task.isCancelled();

        assertTrue(cancelled);
    }

    @Test
    void cancellingTwiceNotifiesOnce() {
        PulpTask task = task(1, 0, PulpTask.NO_REPEATING);
        task.cancel();

        task.cancel();

        verify(this.onCancel).accept(task);
    }

    @Test
    void repeatsWithAPositivePeriod() {
        PulpTask task = task(1, 0, 5);

        boolean repeats = task.repeats();

        assertTrue(repeats);
    }

    @Test
    void doesNotRepeatWithoutAPeriod() {
        PulpTask task = task(1, 0, PulpTask.NO_REPEATING);

        boolean repeats = task.repeats();

        assertFalse(repeats);
    }

    @Test
    void advanceAddsOnePeriod() {
        PulpTask task = task(1, 0, 5);
        task.advance(10);

        long next = task.nextRun();

        assertEquals(15, next);
    }

    @Test
    void earlierTickComesFirst() {
        PulpTask earlier = task(2, 1, PulpTask.NO_REPEATING);
        PulpTask later = task(1, 2, PulpTask.NO_REPEATING);

        int order = earlier.compareTo(later);

        assertTrue(order < 0);
    }

    @Test
    void lowerIdComesFirstOnTheSameTick() {
        PulpTask lower = task(1, 1, PulpTask.NO_REPEATING);
        PulpTask higher = task(2, 1, PulpTask.NO_REPEATING);

        int order = lower.compareTo(higher);

        assertTrue(order < 0);
    }

    @Test
    void sameTickAndIdCompareEqual() {
        PulpTask task = task(1, 1, PulpTask.NO_REPEATING);
        PulpTask same = task(1, 1, PulpTask.NO_REPEATING);

        int order = task.compareTo(same);

        assertEquals(0, order);
    }
}
