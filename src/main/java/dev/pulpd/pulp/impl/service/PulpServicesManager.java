package dev.pulpd.pulp.impl.service;

import dev.pulpd.pulp.impl.event.dispatch.EventDispatcher;
import dev.pulpd.pulp.impl.service.factory.ServiceFactory;
import dev.pulpd.pulp.impl.service.store.ServiceStore;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Lets plugins offer and look up services and announces changes through the {@link EventDispatcher}.
 */
public final class PulpServicesManager implements ServicesManager {

    private final ServiceStore store;
    private final ServiceFactory factory;
    private final EventDispatcher events;

    /**
     * Creates a manager.
     *
     * @param store holds the registrations
     * @param factory builds registrations and their events
     * @param events delivers the register and unregister events
     */
    public PulpServicesManager(ServiceStore store, ServiceFactory factory, EventDispatcher events) {
        this.store = store;
        this.factory = factory;
        this.events = events;
    }

    @Override
    public <T> void register(Class<T> service, @NonNull T provider, Plugin plugin, ServicePriority priority) {
        RegisteredServiceProvider<T> registration = this.factory.provider(service, provider, plugin, priority);
        this.store.add(registration);
        this.events.callEvent(this.factory.registered(registration));
    }

    @Override
    public void unregisterAll(Plugin plugin) {
        announce(this.store.removeIf(registration -> registration.getPlugin().equals(plugin)));
    }

    @Override
    public void unregister(Class<?> service, Object provider) {
        announce(this.store.removeIf(service, registration -> registration.getProvider() == provider));
    }

    @Override
    public void unregister(Object provider) {
        announce(this.store.removeIf(registration -> registration.getProvider() == provider));
    }

    @Override
    public @Nullable <T> T load(Class<T> service) {
        RegisteredServiceProvider<T> registration = getRegistration(service);
        return registration == null ? null : registration.getProvider();
    }

    @Override
    public @Nullable <T> RegisteredServiceProvider<T> getRegistration(Class<T> service) {
        List<RegisteredServiceProvider<T>> registrations = this.store.of(service);
        return registrations.isEmpty() ? null : registrations.getFirst();
    }

    @Override
    public List<RegisteredServiceProvider<?>> getRegistrations(Plugin plugin) {
        return List.copyOf(this.store.of(plugin));
    }

    @Override
    public <T> Collection<RegisteredServiceProvider<T>> getRegistrations(Class<T> service) {
        return this.store.of(service);
    }

    @Override
    public Collection<Class<?>> getKnownServices() {
        return this.store.types();
    }

    @Override
    public <T> boolean isProvidedFor(Class<T> service) {
        return !this.store.of(service).isEmpty();
    }

    private void announce(List<RegisteredServiceProvider<?>> removed) {
        for (RegisteredServiceProvider<?> registration : removed)
            this.events.callEvent(this.factory.unregistered(registration));
    }
}
