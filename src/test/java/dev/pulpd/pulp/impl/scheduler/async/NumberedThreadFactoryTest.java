package dev.pulpd.pulp.impl.scheduler.async;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NumberedThreadFactoryTest {

    @Mock
    private Runnable job;

    private NumberedThreadFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new NumberedThreadFactory("Craft Scheduler Thread - ");
    }

    @Test
    void firstThreadIsNumberOne() {
        Thread thread = this.factory.newThread(this.job);

        assertEquals("Craft Scheduler Thread - 1", thread.getName());
    }

    @Test
    void nextThreadCountsUp() {
        this.factory.newThread(this.job);

        Thread second = this.factory.newThread(this.job);

        assertEquals("Craft Scheduler Thread - 2", second.getName());
    }

    @Test
    void threadsAreDaemons() {
        Thread thread = this.factory.newThread(this.job);

        assertTrue(thread.isDaemon());
    }

    @Test
    void threadRunsTheJob() {
        Thread thread = this.factory.newThread(this.job);

        thread.run();

        verify(this.job).run();
    }
}
