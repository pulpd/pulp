package dev.pulpd.pulp.impl.event.dispatch;

import dev.pulpd.pulp.impl.event.thread.EventThreadCheck;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HandlerListEventDispatcherTest {

    @Mock
    private EventThreadCheck threadCheck;

    @Mock
    private ListenerCaller caller;

    @Mock
    private Event event;

    @Mock
    private HandlerList handlers;

    @Mock
    private RegisteredListener registration;

    @Mock
    private Plugin plugin;

    @Mock
    private Event report;

    @Mock
    private HandlerList reportHandlers;

    private HandlerListEventDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        this.dispatcher = new HandlerListEventDispatcher(this.threadCheck, this.caller);
    }

    private void oneRegistration() {
        when(this.event.getHandlers()).thenReturn(this.handlers);
        when(this.handlers.getRegisteredListeners()).thenReturn(new RegisteredListener[] {this.registration});
        when(this.registration.getPlugin()).thenReturn(this.plugin);
    }

    @Test
    void deliversTheEventToAnEnabledPlugin() {
        oneRegistration();
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.caller.call(this.event, this.registration)).thenReturn(Optional.empty());

        this.dispatcher.callEvent(this.event);

        verify(this.caller).call(this.event, this.registration);
    }

    @Test
    void skipsARegistrationOfADisabledPlugin() {
        oneRegistration();
        when(this.plugin.isEnabled()).thenReturn(false);

        this.dispatcher.callEvent(this.event);

        verifyNoInteractions(this.caller);
    }

    @Test
    void deliversNothingWhenTheThreadCheckRejectsTheEvent() {
        doThrow(new IllegalStateException("wrong thread")).when(this.threadCheck).check(this.event);

        assertThrows(IllegalStateException.class, () -> this.dispatcher.callEvent(this.event));

        verifyNoInteractions(this.caller);
    }

    @Test
    void firesTheEventThatReportsAFailedListener() {
        oneRegistration();
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.caller.call(this.event, this.registration)).thenReturn(Optional.of(this.report));
        when(this.report.getHandlers()).thenReturn(this.reportHandlers);
        when(this.reportHandlers.getRegisteredListeners()).thenReturn(new RegisteredListener[0]);

        this.dispatcher.callEvent(this.event);

        verify(this.reportHandlers).getRegisteredListeners();
    }
}
