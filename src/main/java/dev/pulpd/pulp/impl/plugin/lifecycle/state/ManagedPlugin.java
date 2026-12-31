package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import java.util.Objects;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Groups what the lifecycle needs to manage one loaded plugin.
 *
 * @param candidate the plugin's archive and descriptor
 * @param loader the plugin's class loader
 * @param plugin the plugin object
 */
public record ManagedPlugin(PluginCandidate candidate, PluginClassLoader loader, JavaPlugin plugin) {

    /**
     * Checks that every component is present.
     *
     * @param candidate the plugin's archive and descriptor
     * @param loader the plugin's class loader
     * @param plugin the plugin object
     */
    public ManagedPlugin {
        Objects.requireNonNull(candidate, "candidate");
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(plugin, "plugin");
    }

    /**
     * Returns the plugin's name.
     *
     * @return the name from the plugin's descriptor
     */
    public String name() {
        return this.candidate().name();
    }
}
