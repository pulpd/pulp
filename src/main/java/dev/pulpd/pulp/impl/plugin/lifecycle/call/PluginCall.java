package dev.pulpd.pulp.impl.plugin.lifecycle.call;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Moves one plugin through one step of its life.
 */
@FunctionalInterface
public interface PluginCall {

    /**
     * Runs the step on a plugin.
     *
     * @param plugin the plugin to move
     */
    void run(JavaPlugin plugin);
}
