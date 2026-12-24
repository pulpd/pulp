package dev.pulpd.pulp.impl.scheduler.task;

import dev.pulpd.pulp.impl.scheduler.queue.TaskQueue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdTaskFactoryTest {

    @Mock
    private TaskIds ids;

    @Mock
    private TaskQueue queue;

    @Mock
    private Plugin plugin;

    @Mock
    private Consumer<BukkitTask> job;

    private IdTaskFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new IdTaskFactory(this.ids, this.queue);
    }

    @Test
    void buildsATaskWithTheNextId() {
        when(this.ids.next()).thenReturn(9);

        PulpTask task = this.factory.create(this.plugin, this.job, false, 4, 2);

        assertEquals(9, task.getTaskId());
        assertSame(this.plugin, task.getOwner());
        assertFalse(task.isSync());
        assertEquals(4, task.nextRun());
        assertTrue(task.repeats());
    }

    @Test
    void cancellingTheTaskMakesTheQueueForgetIt() {
        when(this.ids.next()).thenReturn(9);
        PulpTask task = this.factory.create(this.plugin, this.job, true, 0, PulpTask.NO_REPEATING);

        task.cancel();

        verify(this.queue).forget(task);
    }
}
