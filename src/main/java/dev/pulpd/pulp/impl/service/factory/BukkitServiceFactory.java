package dev.pulpd.pulp.impl.service.factory;

import org.bukkit.event.Event;
import org.bukkit.event.server.ServiceRegisterEvent;
import org.bukkit.event.server.ServiceUnregisterEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;

/**
 * Builds the standard Bukkit registration and service events.
 */
public final class BukkitServiceFactory implements ServiceFactory {

    /**
     * Creates a factory.
     */
    public BukkitServiceFactory() {}

    @Override
    public <T> RegisteredServiceProvider<T> provider(Class<T> service, T provider, Plugin plugin,
                                                     ServicePriority priority) {
        return new RegisteredServiceProvider<>(service, provider, priority, plugin);
    }

    @Override
    public Event registered(RegisteredServiceProvider<?> registration) {
        return new ServiceRegisterEvent(registration);
    }

    @Override
    public Event unregistered(RegisteredServiceProvider<?> registration) {
        return new ServiceUnregisterEvent(registration);
    }
}
