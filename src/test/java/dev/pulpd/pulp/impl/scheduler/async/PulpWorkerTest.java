package dev.pulpd.pulp.impl.scheduler.async;

import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class PulpWorkerTest {

    @Mock
    private Plugin plugin;

    @Test
    void exposesWhatItWasMadeWith() {
        Thread thread = Thread.currentThread();

        PulpWorker worker = new PulpWorker(5, this.plugin, thread);

        assertEquals(5, worker.getTaskId());
        assertSame(this.plugin, worker.getOwner());
        assertSame(thread, worker.getThread());
    }
}
