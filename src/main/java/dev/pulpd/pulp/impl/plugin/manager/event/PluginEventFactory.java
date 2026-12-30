package dev.pulpd.pulp.impl.plugin.manager.event;

import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;

/**
 * Builds the events that tell a server a plugin was enabled or is being disabled.
 */
public interface PluginEventFactory {

    /**
     * Makes the event for a plugin that was just enabled.
     *
     * @param plugin the enabled plugin
     * @return the event to fire
     */
    PluginEnableEvent enabled(Plugin plugin);

    /**
     * Makes the event for a plugin that is about to be disabled.
     *
     * @param plugin the plugin about to be disabled
     * @return the event to fire
     */
    PluginDisableEvent disabling(Plugin plugin);
}
