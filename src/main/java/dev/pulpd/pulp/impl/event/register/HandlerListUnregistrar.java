package dev.pulpd.pulp.impl.event.register;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

/**
 * Removes a plugin's handlers from the {@code HandlerList} of every event class.
 */
public final class HandlerListUnregistrar implements HandlerUnregistrar {

    /**
     * Creates an unregistrar.
     */
    public HandlerListUnregistrar() {}

    @Override
    public void unregisterAll(Plugin plugin) {
        HandlerList.unregisterAll(plugin);
    }

    @Override
    public void unregisterEverything() {
        HandlerList.unregisterAll();
    }
}
