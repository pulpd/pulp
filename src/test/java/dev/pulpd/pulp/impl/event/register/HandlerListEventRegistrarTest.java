package dev.pulpd.pulp.impl.event.register;

import dev.pulpd.pulp.impl.event.fixture.FixtureEvent;
import dev.pulpd.pulp.impl.event.scan.ListenerScanner;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HandlerListEventRegistrarTest {

    @Mock
    private ListenerScanner scanner;

    @Mock
    private HandlerListFinder finder;

    @Mock
    private HandlerList handlers;

    @Mock
    private Plugin plugin;

    @Mock
    private Listener listener;

    @Mock
    private EventExecutor executor;

    @Mock
    private RegisteredListener scanned;

    private HandlerListEventRegistrar registrar;

    @BeforeEach
    void setUp() {
        when(this.listener.toString()).thenReturn("FixtureListener");
        this.registrar = new HandlerListEventRegistrar(this.scanner, this.finder);
    }

    @Test
    void registersEveryScannedHandlerInTheListOfItsEvents() {
        Map<Class<? extends Event>, Set<RegisteredListener>> found = Map.of(FixtureEvent.class, Set.of(this.scanned));
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.scanner.scan(this.listener, this.plugin)).thenReturn(found);
        when(this.finder.find(FixtureEvent.class)).thenReturn(this.handlers);

        this.registrar.registerEvents(this.listener, this.plugin);

        verify(this.handlers).registerAll(Set.of(this.scanned));
    }

    @Test
    void refusesToRegisterListenersOfADisabledPlugin() {
        when(this.plugin.isEnabled()).thenReturn(false);

        assertThrows(IllegalPluginAccessException.class,
                () -> this.registrar.registerEvents(this.listener, this.plugin));

        verifyNoInteractions(this.scanner);
    }

    @Test
    void registersOneHandlerThatDoesNotIgnoreCancelledEvents() {
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.finder.find(FixtureEvent.class)).thenReturn(this.handlers);

        this.registrar.registerEvent(FixtureEvent.class, this.listener, EventPriority.LOW, this.executor, this.plugin);

        RegisteredListener registered = captured();
        assertFalse(registered.isIgnoringCancelled());
        assertEquals(EventPriority.LOW, registered.getPriority());
    }

    @Test
    void registersOneHandlerThatIgnoresCancelledEvents() {
        when(this.plugin.isEnabled()).thenReturn(true);
        when(this.finder.find(FixtureEvent.class)).thenReturn(this.handlers);

        this.registrar.registerEvent(FixtureEvent.class, this.listener, EventPriority.NORMAL, this.executor,
                this.plugin, true);

        RegisteredListener registered = captured();
        assertTrue(registered.isIgnoringCancelled());
        assertSame(this.plugin, registered.getPlugin());
        assertSame(this.listener, registered.getListener());
    }

    @Test
    void refusesToRegisterOneHandlerOfADisabledPlugin() {
        when(this.plugin.isEnabled()).thenReturn(false);

        assertThrows(IllegalPluginAccessException.class, () -> this.registrar.registerEvent(FixtureEvent.class,
                this.listener, EventPriority.NORMAL, this.executor, this.plugin));

        verifyNoInteractions(this.finder);
    }

    private RegisteredListener captured() {
        ArgumentCaptor<RegisteredListener> captor = ArgumentCaptor.forClass(RegisteredListener.class);
        verify(this.handlers).register(captor.capture());
        return captor.getValue();
    }
}
