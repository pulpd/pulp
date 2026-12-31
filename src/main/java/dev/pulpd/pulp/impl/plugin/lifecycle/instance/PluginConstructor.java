package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import org.bukkit.plugin.InvalidPluginException;

/**
 * Calls a class's no argument constructor, which for a plugin is its main class.
 */
@FunctionalInterface
public interface PluginConstructor {

    /**
     * Constructs an object.
     *
     * @param type the class to construct, a plugin's main class
     * @return the new object
     * @param <T> the type to construct
     * @throws InvalidPluginException if the constructor is missing or throws
     */
    <T> T construct(Class<T> type) throws InvalidPluginException;
}
