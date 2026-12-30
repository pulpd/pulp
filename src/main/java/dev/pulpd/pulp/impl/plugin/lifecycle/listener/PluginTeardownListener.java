package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import dev.pulpd.pulp.impl.event.dispatch.EventDispatcher;
import dev.pulpd.pulp.impl.event.register.HandlerUnregistrar;
import dev.pulpd.pulp.impl.plugin.manager.event.PluginEventFactory;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

/**
 * Announces plugins being enabled and disabled.
 *
 * <p>Once a plugin is disabled, its scheduled tasks, its registered services and its event
 * handlers are dropped.
 *
 * @implNote Plugin channels are not supported here; they arrive with the messaging step.
 */
public final class PluginTeardownListener implements PluginLifecycleListener {

    private final EventDispatcher events;
    private final PluginEventFactory eventFactory;
    private final BukkitScheduler scheduler;
    private final ServicesManager services;
    private final HandlerUnregistrar handlers;

    /**
     * Creates a listener.
     *
     * @param events delivers the enable and disable events
     * @param eventFactory builds those events
     * @param scheduler cancels the tasks of a disabled plugin
     * @param services forgets the services of a disabled plugin
     * @param handlers removes the event handlers of a disabled plugin
     */
    public PluginTeardownListener(EventDispatcher events, PluginEventFactory eventFactory, BukkitScheduler scheduler,
                                  ServicesManager services, HandlerUnregistrar handlers) {
        this.events = events;
        this.eventFactory = eventFactory;
        this.scheduler = scheduler;
        this.services = services;
        this.handlers = handlers;
    }

    @Override
    public void enabled(JavaPlugin plugin) {
        this.events.callEvent(this.eventFactory.enabled(plugin));
    }

    @Override
    public void disabling(JavaPlugin plugin) {
        this.events.callEvent(this.eventFactory.disabling(plugin));
    }

    @Override
    public void disabled(JavaPlugin plugin) {
        this.scheduler.cancelTasks(plugin);
        this.services.unregisterAll(plugin);
        this.handlers.unregisterAll(plugin);
    }
}
