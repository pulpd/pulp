package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Hears about plugins being enabled and disabled so that events can be fired and a plugin's tasks
 * and listeners dropped.
 */
public interface PluginLifecycleListener {

    /**
     * Called after a plugin was enabled.
     *
     * @param plugin the plugin that is now enabled
     */
    void enabled(JavaPlugin plugin);

    /**
     * Called before a plugin is disabled, while its class loader is still open.
     *
     * @param plugin the plugin that is about to be disabled
     */
    void disabling(JavaPlugin plugin);

    /**
     * Called after a plugin was disabled, before its class loader is closed.
     *
     * @param plugin the plugin that is now disabled
     */
    void disabled(JavaPlugin plugin);
}
