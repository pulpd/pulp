package dev.pulpd.pulp.impl.service.factory;

import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;

/**
 * Builds the objects the services manager hands out and announces, so it never calls their
 * constructor itself.
 */
public interface ServiceFactory {

    /**
     * Wraps a provider with the plugin and priority it was registered with.
     *
     * @param service the service type
     * @param provider the implementation
     * @param plugin the plugin offering it
     * @param priority how strongly it is preferred
     * @return the registration
     * @param <T> the service type
     */
    <T> RegisteredServiceProvider<T> provider(Class<T> service, T provider, Plugin plugin, ServicePriority priority);

    /**
     * Builds the event announcing that a provider was registered.
     *
     * @param registration the new registration
     * @return the event to fire
     */
    Event registered(RegisteredServiceProvider<?> registration);

    /**
     * Builds the event announcing that a provider was unregistered.
     *
     * @param registration the removed registration
     * @return the event to fire
     */
    Event unregistered(RegisteredServiceProvider<?> registration);
}
