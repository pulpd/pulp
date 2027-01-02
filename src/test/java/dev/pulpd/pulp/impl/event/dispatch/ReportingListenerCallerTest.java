package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportingListenerCallerTest {

    @Mock
    private FailureEvents failures;

    @Mock
    private Logger logger;

    @Mock
    private Event event;

    @Mock
    private RegisteredListener registration;

    @Mock
    private Plugin plugin;

    @Mock
    private PluginMeta meta;

    @Mock
    private Event report;

    private ReportingListenerCaller caller;

    @BeforeEach
    void setUp() {
        this.caller = new ReportingListenerCaller(this.failures, this.logger);
    }

    private void namedPlugin() {
        when(this.registration.getPlugin()).thenReturn(this.plugin);
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
    }

    @Test
    void callsTheListenerWithTheEvent() throws Exception {
        this.caller.call(this.event, this.registration);

        verify(this.registration).callEvent(this.event);
    }

    @Test
    void reportsNothingWhenTheListenerSucceeds() {
        Optional<Event> result = this.caller.call(this.event, this.registration);

        assertEquals(Optional.empty(), result);
    }

    @Test
    void logsAFailure() throws Exception {
        namedPlugin();
        RuntimeException failure = new RuntimeException("boom!");
        when(this.event.getEventName()).thenReturn("DemoEvent");
        doThrow(failure).when(this.registration).callEvent(this.event);
        when(this.failures.of("Could not pass event DemoEvent to Shop v1.0", failure, this.registration, this.event))
                .thenReturn(this.report);

        this.caller.call(this.event, this.registration);

        verify(this.logger).error("Could not pass event DemoEvent to Shop v1.0", failure);
    }

    @Test
    void returnsTheEventThatReportsAFailure() throws Exception {
        namedPlugin();
        RuntimeException failure = new RuntimeException("boom!");
        when(this.event.getEventName()).thenReturn("DemoEvent");
        doThrow(failure).when(this.registration).callEvent(this.event);
        when(this.failures.of("Could not pass event DemoEvent to Shop v1.0", failure, this.registration, this.event))
                .thenReturn(this.report);

        Optional<Event> result = this.caller.call(this.event, this.registration);

        assertEquals(Optional.of(this.report), result);
    }

    @Test
    void logsAnEventExceptionToo() throws Exception {
        namedPlugin();
        EventException failure = new EventException("bad");
        when(this.event.getEventName()).thenReturn("DemoEvent");
        doThrow(failure).when(this.registration).callEvent(this.event);
        when(this.failures.of(anyString(), any(), any(), any())).thenReturn(this.report);

        this.caller.call(this.event, this.registration);

        verify(this.logger).error("Could not pass event DemoEvent to Shop v1.0", failure);
    }

    @Test
    void logsAFailureOfAServerExceptionEvent() throws Exception {
        ServerExceptionEvent serverException = mock(ServerExceptionEvent.class);
        RuntimeException failure = new RuntimeException("boom!");
        namedPlugin();
        when(serverException.getEventName()).thenReturn("ServerExceptionEvent");
        doThrow(failure).when(this.registration).callEvent(serverException);

        this.caller.call(serverException, this.registration);

        verify(this.logger).error("Could not pass event ServerExceptionEvent to Shop v1.0", failure);
    }

    @Test
    void doesNotReportAFailureOfAServerExceptionEventAgain() throws Exception {
        ServerExceptionEvent serverException = mock(ServerExceptionEvent.class);
        RuntimeException failure = new RuntimeException("boom!");
        namedPlugin();
        when(serverException.getEventName()).thenReturn("ServerExceptionEvent");
        doThrow(failure).when(this.registration).callEvent(serverException);

        this.caller.call(serverException, this.registration);

        verifyNoInteractions(this.failures);
    }

    @Test
    void stopsFurtherNagsAfterNaggingAPlugin() throws Exception {
        namedPlugin();
        when(this.meta.getAuthors()).thenReturn(List.of("Very very cool Author"));
        when(this.plugin.isNaggable()).thenReturn(true);
        doThrow(new AuthorNagException("old api")).when(this.registration).callEvent(this.event);

        this.caller.call(this.event, this.registration);

        verify(this.plugin).setNaggable(false);
    }

    @Test
    void namesTheAuthorsForANag() throws Exception {
        namedPlugin();
        when(this.meta.getAuthors()).thenReturn(List.of("Very very cool Author"));
        when(this.plugin.isNaggable()).thenReturn(true);
        doThrow(new AuthorNagException("old api")).when(this.registration).callEvent(this.event);

        this.caller.call(this.event, this.registration);

        verify(this.logger).error("Nag author(s): '{}' of '{}' about the following: {}", List.of("Very very cool Author"),
                "Shop v1.0", "old api");
        verifyNoInteractions(this.failures);
    }

    @Test
    void doesNotNagAPluginThatIsNoLongerNaggable() throws Exception {
        when(this.registration.getPlugin()).thenReturn(this.plugin);
        when(this.plugin.isNaggable()).thenReturn(false);
        doThrow(new AuthorNagException("old api")).when(this.registration).callEvent(this.event);

        this.caller.call(this.event, this.registration);

        verifyNoInteractions(this.logger, this.failures);
    }
}
