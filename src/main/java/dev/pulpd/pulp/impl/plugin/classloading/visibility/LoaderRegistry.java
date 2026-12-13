package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Remembers which plugins have a class loader so that plugins can look up each other's classes.
 *
 * <p>Plugins are kept in the order they were registered.
 */
public final class LoaderRegistry {

    private final Object writeLock = new Object();
    private volatile Map<String, OwnClassFinder> finders = Map.of();
    private volatile Map<String, OwnClassFinder> open = Map.of();

    /**
     * Creates an empty registry.
     */
    public LoaderRegistry() {}

    /**
     * Adds a plugin's class finder.
     *
     * @param key the plugin's name key
     * @param finder finds classes in the plugin's own jar
     * @param isOpen whether every plugin that looks globally may see the plugin's classes
     * @throws IllegalStateException if a plugin with the same key is already registered
     */
    public void register(String key, OwnClassFinder finder, boolean isOpen) {
        synchronized (this.writeLock) {
            if (this.finders.containsKey(key))
                throw new IllegalStateException("A class loader is already registered for " + key);
            this.finders = with(this.finders, key, finder);
            if (isOpen) this.open = with(this.open, key, finder);
        }
    }

    /**
     * Removes a plugin. Does nothing if it is not registered.
     *
     * @param key the plugin's name key
     */
    public void unregister(String key) {
        synchronized (this.writeLock) {
            this.finders = without(this.finders, key);
            this.open = without(this.open, key);
        }
    }

    /**
     * Gets one plugin's class finder, open or not.
     *
     * @param key the plugin's name key
     * @return the finder, or {@code null} if the plugin is not registered
     */
    public @Nullable OwnClassFinder get(String key) {
        return this.finders.get(key);
    }

    /**
     * Lists the open plugins.
     *
     * @return the open plugins' finders by name key in registration order as an unmodifiable
     *         snapshot
     */
    public Map<String, OwnClassFinder> open() {
        return this.open;
    }

    private static Map<String, OwnClassFinder> with(Map<String, OwnClassFinder> map, String key, OwnClassFinder finder) {
        Map<String, OwnClassFinder> copy = new LinkedHashMap<>(map);
        copy.put(key, finder);
        return Collections.unmodifiableMap(copy);
    }

    private static Map<String, OwnClassFinder> without(Map<String, OwnClassFinder> map, String key) {
        if (!map.containsKey(key)) return map;
        Map<String, OwnClassFinder> copy = new LinkedHashMap<>(map);
        copy.remove(key);
        return Collections.unmodifiableMap(copy);
    }
}
