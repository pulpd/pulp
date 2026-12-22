package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import dev.pulpd.pulp.impl.event.thread.ServerThread;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HandlerListEventDispatcherTest {

    @Mock
    private ServerThread thread;

    @Mock
    private FailureEvents failures;

    @Mock
    private Logger logger;

    @Mock
    private Event event;

    @Mock
    private HandlerList handlers;

    @Mock
    private RegisteredListener registration;

    @Mock
    private Plugin plugin;

    @Mock
    private PluginMeta meta;

    private HandlerListEventDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        this.dispatcher = new HandlerListEventDispatcher(this.thread, this.failures, this.logger);
    }

    private void primaryThreadWithOneRegistration() {
        when(this.thread.isPrimary()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(false);
        when(this.event.getHandlers()).thenReturn(this.handlers);
        when(this.handlers.getRegisteredListeners()).thenReturn(new RegisteredListener[] {this.registration});
        when(this.registration.getPlugin()).thenReturn(this.plugin);
        when(this.plugin.isEnabled()).thenReturn(true);
    }

    private void namedPlugin() {
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
        when(this.event.getEventName()).thenReturn("DemoEvent");
    }

    @Test
    void deliversTheEventToAnEnabledPlugin() throws Exception {
        primaryThreadWithOneRegistration();

        this.dispatcher.callEvent(this.event);

        verify(this.registration).callEvent(this.event);
    }

    @Test
    void skipsARegistrationOfADisabledPlugin() throws Exception {
        primaryThreadWithOneRegistration();
        when(this.plugin.isEnabled()).thenReturn(false);

        this.dispatcher.callEvent(this.event);

        verify(this.registration, never()).callEvent(any());
    }

    @Test
    void rejectsAnAsyncEventOnThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(true);
        when(this.event.getEventName()).thenReturn("DemoEvent");

        assertThrows(IllegalStateException.class, () -> this.dispatcher.callEvent(this.event));
    }

    @Test
    void rejectsASyncEventOffThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.thread.isStopping()).thenReturn(false);
        when(this.event.isAsynchronous()).thenReturn(false);
        when(this.event.getEventName()).thenReturn("DemoEvent");

        assertThrows(IllegalStateException.class, () -> this.dispatcher.callEvent(this.event));
    }

    @Test
    void allowsASyncEventOffThePrimaryThreadWhileStopping() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.thread.isStopping()).thenReturn(true);
        when(this.event.isAsynchronous()).thenReturn(false);
        when(this.event.getHandlers()).thenReturn(this.handlers);
        when(this.handlers.getRegisteredListeners()).thenReturn(new RegisteredListener[0]);

        this.dispatcher.callEvent(this.event);

        verifyNoInteractions(this.failures);
    }

    @Test
    void allowsAnAsyncEventOffThePrimaryThread() {
        when(this.thread.isPrimary()).thenReturn(false);
        when(this.event.isAsynchronous()).thenReturn(true);
        when(this.event.getHandlers()).thenReturn(this.handlers);
        when(this.handlers.getRegisteredListeners()).thenReturn(new RegisteredListener[0]);

        this.dispatcher.callEvent(this.event);

        verifyNoInteractions(this.failures);
    }

    @Test
    void logsAFailureAndReportsItWithAFailureEvent() throws Exception {
        primaryThreadWithOneRegistration();
        namedPlugin();
        RuntimeException failure = new RuntimeException("boom!");
        Event report = mock(Event.class);
        HandlerList reportHandlers = mock(HandlerList.class);
        doThrow(failure).when(this.registration).callEvent(this.event);
        when(this.failures.of("Could not pass event DemoEvent to Shop v1.0", failure, this.registration, this.event))
                .thenReturn(report);
        when(report.isAsynchronous()).thenReturn(false);
        when(report.getHandlers()).thenReturn(reportHandlers);
        when(reportHandlers.getRegisteredListeners()).thenReturn(new RegisteredListener[0]);

        this.dispatcher.callEvent(this.event);

        verify(this.logger).error("Could not pass event DemoEvent to Shop v1.0", failure);
        verify(reportHandlers).getRegisteredListeners();
    }

    @Test
    void logsAnEventExceptionToo() throws Exception {
        primaryThreadWithOneRegistration();
        namedPlugin();
        EventException failure = new EventException("bad");
        Event report = mock(Event.class);
        HandlerList reportHandlers = mock(HandlerList.class);
        doThrow(failure).when(this.registration).callEvent(this.event);
        when(this.failures.of(anyString(), any(), any(), any())).thenReturn(report);
        when(report.getHandlers()).thenReturn(reportHandlers);
        when(reportHandlers.getRegisteredListeners()).thenReturn(new RegisteredListener[0]);

        this.dispatcher.callEvent(this.event);

        verify(this.logger).error("Could not pass event DemoEvent to Shop v1.0", failure);
    }

    @Test
    void doesNotReportAFailureOfAServerExceptionEventAgain() throws Exception {
        ServerExceptionEvent serverException = mock(ServerExceptionEvent.class);
        RuntimeException failure = new RuntimeException("boom!");
        when(this.thread.isPrimary()).thenReturn(true);
        when(serverException.isAsynchronous()).thenReturn(false);
        when(serverException.getHandlers()).thenReturn(this.handlers);
        when(serverException.getEventName()).thenReturn("ServerExceptionEvent");
        when(this.handlers.getRegisteredListeners()).thenReturn(new RegisteredListener[] {this.registration});
        when(this.registration.getPlugin()).thenReturn(this.plugin);
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
        doThrow(failure).when(this.registration).callEvent(serverException);

        this.dispatcher.callEvent(serverException);

        verify(this.logger).error("Could not pass event ServerExceptionEvent to Shop v1.0", failure);
        verifyNoInteractions(this.failures);
    }

    @Test
    void namesAnAuthorOnlyOnceForANag() throws Exception {
        primaryThreadWithOneRegistration();
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
        when(this.meta.getAuthors()).thenReturn(List.of("Very very cool Author"));
        when(this.plugin.isNaggable()).thenReturn(true, false);
        doThrow(new AuthorNagException("old api")).when(this.registration).callEvent(this.event);

        this.dispatcher.callEvent(this.event);
        this.dispatcher.callEvent(this.event);

        verify(this.plugin).setNaggable(false);
        verify(this.logger).error("Nag author(s): '{}' of '{}' about the following: {}", List.of("Very very cool Author"),
                "Shop v1.0", "old api");
        verifyNoInteractions(this.failures);
    }
}
