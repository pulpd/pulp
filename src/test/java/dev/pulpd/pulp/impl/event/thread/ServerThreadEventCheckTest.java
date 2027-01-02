package dev.pulpd.pulp.impl.event.thread;

import org.bukkit.event.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServerThreadEventCheckTest {

    @Mock
    private ServerThread thread;

    @Mock
    private Event event;

    private ServerThreadEventCheck check;

    @BeforeEach
    void setUp() {
        this.check = new ServerThreadEventCheck(this.thread);
    }

    @Test
    void rejectsAnAsyncEventOnThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(true);
        when(this.event.getEventName()).thenReturn("DemoEvent");

        assertThrows(IllegalStateException.class, () -> this.check.check(this.event));
    }

    @Test
    void rejectsASyncEventOffThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.thread.isStopping()).thenReturn(false);
        when(this.event.isAsynchronous()).thenReturn(false);
        when(this.event.getEventName()).thenReturn("DemoEvent");

        assertThrows(IllegalStateException.class, () -> this.check.check(this.event));
    }

    @Test
    void allowsASyncEventOnThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(false);

        this.check.check(this.event);

        verify(this.thread, never()).isStopping();
    }

    @Test
    void allowsASyncEventOffThePrimaryThreadWhileStopping() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.thread.isStopping()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(false);

        this.check.check(this.event);

        verify(this.thread).isStopping();
    }
    @Test
    void allowsAnAsyncEventOffThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.event.isAsynchronous()).thenReturn(true);

        this.check.check(this.event);

        verify(this.thread, never()).isStopping();
    }
}
