package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Builds a plugin's main object from its class loader.
 */
@FunctionalInterface
public interface PluginInstantiator {

    /**
     * Loads a plugin's main class and constructs it.
     *
     * @param loader the plugin's class loader, which names the main class
     * @return the new plugin object, already initialised by {@code JavaPlugin}'s constructor
     * @throws InvalidPluginException if the main class is missing, forbidden, is not a
     *                                {@code JavaPlugin} or cannot be constructed
     */
    JavaPlugin instantiate(PluginClassLoader loader) throws InvalidPluginException;
}
