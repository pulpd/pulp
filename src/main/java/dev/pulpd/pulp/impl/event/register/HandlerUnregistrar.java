package dev.pulpd.pulp.impl.event.register;

import org.bukkit.plugin.Plugin;

/**
 * Removes the event handlers a plugin registered.
 */
public interface HandlerUnregistrar {

    /**
     * Removes every handler that belongs to a plugin from every event.
     *
     * @param plugin the plugin whose handlers go
     */
    void unregisterAll(Plugin plugin);

    /**
     * Removes every handler of every plugin from every event.
     */
    void unregisterEverything();
}
