package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import dev.pulpd.pulp.impl.event.dispatch.EventDispatcher;
import dev.pulpd.pulp.impl.event.register.HandlerUnregistrar;
import dev.pulpd.pulp.impl.plugin.manager.event.PluginEventFactory;
import org.bukkit.event.Event;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PluginTeardownListenerTest {

    @Mock
    private EventDispatcher events;

    @Mock
    private PluginEventFactory eventFactory;

    @Mock
    private BukkitScheduler scheduler;

    @Mock
    private ServicesManager services;

    @Mock
    private HandlerUnregistrar handlers;

    @Mock
    private JavaPlugin plugin;

    @Mock
    private PluginEnableEvent enableEvent;

    @Mock
    private PluginDisableEvent disableEvent;

    private PluginTeardownListener listener;

    @BeforeEach
    void setUp() {
        this.listener = new PluginTeardownListener(this.events, this.eventFactory, this.scheduler, this.services,
                this.handlers);
    }

    @Test
    void firesTheEnableEventAfterEnabling() {
        when(this.eventFactory.enabled(this.plugin)).thenReturn(this.enableEvent);

        this.listener.enabled(this.plugin);

        verify(this.events).callEvent(this.enableEvent);
    }

    @Test
    void firesTheDisableEventAfterDisabling() {
        when(this.eventFactory.disabling(this.plugin)).thenReturn(this.disableEvent);

        this.listener.disabling(this.plugin);

        verify(this.events).callEvent(this.disableEvent);
        verifyNoInteractions(this.scheduler, this.services, this.handlers);
    }

    @Test
    void dropsTasksServicesAndHandlersAfterDisabling() {
        this.listener.disabled(this.plugin);

        InOrder order = inOrder(this.scheduler, this.services, this.handlers);
        order.verify(this.scheduler).cancelTasks(this.plugin);
        order.verify(this.services).unregisterAll(this.plugin);
        order.verify(this.handlers).unregisterAll(this.plugin);
        verifyNoInteractions(this.events);
    }
}
