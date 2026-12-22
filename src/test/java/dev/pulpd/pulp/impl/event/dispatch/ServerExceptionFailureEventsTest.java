package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerEventException;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServerExceptionFailureEventsTest {

    @Mock
    private RegisteredListener registration;

    @Mock
    private Plugin plugin;

    @Mock
    private Listener listener;

    @Mock
    private Event cause;

    @Test
    void wrapsTheFailureInAServerExceptionEvent() {
        RuntimeException failure = new RuntimeException("boom!");
        when(this.registration.getPlugin()).thenReturn(this.plugin);
        when(this.registration.getListener()).thenReturn(this.listener);

        Event event;
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            event = new ServerExceptionFailureEvents().of("Could not pass", failure, this.registration, this.cause);
        }

        ServerExceptionEvent report = assertInstanceOf(ServerExceptionEvent.class, event);
        ServerEventException exception = assertInstanceOf(ServerEventException.class, report.getException());
        assertEquals("Could not pass", exception.getMessage());
        assertSame(failure, exception.getCause());
    }
}
