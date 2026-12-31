package dev.pulpd.pulp.impl.plugin.lifecycle.load;

import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.bukkit.plugin.InvalidPluginException;

/**
 * Loads one plugin: its class loader, its plugin object and its {@code onLoad}.
 */
@FunctionalInterface
public interface ManagedPluginFactory {

    /**
     * Loads a plugin. If this fails, nothing is left open.
     *
     * @param candidate the plugin's archive and descriptor
     * @return the loaded plugin
     * @throws InvalidPluginException if the plugin object cannot be built
     */
    ManagedPlugin create(PluginCandidate candidate) throws InvalidPluginException;
}
