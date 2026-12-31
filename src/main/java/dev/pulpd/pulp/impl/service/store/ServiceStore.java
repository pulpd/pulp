package dev.pulpd.pulp.impl.service.store;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Holds service registrations per service type with the best provider first.
 *
 * @implNote Each type maps to an immutable list that is replaced atomically so readers never see a
 *           half edited list
 */
public final class ServiceStore {

    private final Map<Class<?>, List<RegisteredServiceProvider<?>>> providers = new ConcurrentHashMap<>();

    /**
     * Creates an empty store.
     */
    public ServiceStore() {}

    /**
     * Adds a registration after those with the same or higher priority so the first provider
     * registered at a priority stays first.
     *
     * @param registration the registration to add
     */
    public void add(RegisteredServiceProvider<?> registration) {
        this.providers.compute(registration.getService(), (_, current) -> {
            List<RegisteredServiceProvider<?>> next = current == null ? new ArrayList<>() : new ArrayList<>(current);
            next.add(registration);
            Collections.sort(next);
            return Collections.unmodifiableList(next);
        });
    }

    /**
     * Removes every registration the filter accepts.
     *
     * @param filter picks the registrations to remove
     * @return the registrations that were removed, in no particular order
     */
    public List<RegisteredServiceProvider<?>> removeIf(Predicate<RegisteredServiceProvider<?>> filter) {
        List<RegisteredServiceProvider<?>> removed = new ArrayList<>();
        for (Class<?> type : this.providers.keySet()) removeFrom(type, filter, removed);
        return removed;
    }

    /**
     * Removes the registrations of one service type that the filter accepts.
     *
     * @param type the service type
     * @param filter picks the registrations to remove
     * @return the registrations that were removed
     */
    public List<RegisteredServiceProvider<?>> removeIf(Class<?> type, Predicate<RegisteredServiceProvider<?>> filter) {
        List<RegisteredServiceProvider<?>> removed = new ArrayList<>();
        removeFrom(type, filter, removed);
        return removed;
    }

    /**
     * Lists the registrations of a service type.
     *
     * @param type the service type
     * @return an unmodifiable list, best provider first, empty when none
     * @param <T> the service type
     */
    @SuppressWarnings("unchecked")
    public <T> List<RegisteredServiceProvider<T>> of(Class<T> type) {
        return (List<RegisteredServiceProvider<T>>) (List<?>) this.providers.getOrDefault(type, List.of());
    }

    /**
     * Lists the registrations a plugin made.
     *
     * @param plugin the plugin
     * @return the plugin's registrations across all service types
     */
    public List<RegisteredServiceProvider<?>> of(Plugin plugin) {
        List<RegisteredServiceProvider<?>> found = new ArrayList<>();
        for (List<RegisteredServiceProvider<?>> list : this.providers.values())
            for (RegisteredServiceProvider<?> registration : list)
                if (registration.getPlugin().equals(plugin)) found.add(registration);
        return found;
    }

    /**
     * Lists the service types that have at least one provider.
     *
     * @return an unmodifiable snapshot of the types
     */
    public Set<Class<?>> types() {
        return Set.copyOf(this.providers.keySet());
    }

    /**
     * Removes the matching registrations of one service type.
     *
     * @param type the service type
     * @param filter which registrations to remove
     * @param removed receives the removed registrations
     */
    private void removeFrom(Class<?> type, Predicate<RegisteredServiceProvider<?>> filter,
                            List<RegisteredServiceProvider<?>> removed) {
        this.providers.computeIfPresent(type, (key, current) -> {
            List<RegisteredServiceProvider<?>> kept = new ArrayList<>();
            for (RegisteredServiceProvider<?> registration : current)
                (filter.test(registration) ? removed : kept).add(registration);
            return kept.isEmpty() ? null : Collections.unmodifiableList(kept);
        });
    }
}
