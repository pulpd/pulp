package dev.pulpd.pulp.impl.plugin.manager.event;

import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;

/**
 * Builds Bukkit's own plugin enable and disable events.
 */
public final class BukkitPluginEventFactory implements PluginEventFactory {

    /**
     * Creates a factory.
     */
    public BukkitPluginEventFactory() {}

    @Override
    public PluginEnableEvent enabled(Plugin plugin) {
        return new PluginEnableEvent(plugin);
    }

    @Override
    public PluginDisableEvent disabling(Plugin plugin) {
        return new PluginDisableEvent(plugin);
    }
}
