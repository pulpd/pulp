package dev.pulpd.pulp.impl.plugin.classloading.init;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Gives a plugin that was just constructed everything {@code JavaPlugin} fills in after construction.
 */
@FunctionalInterface
public interface PluginInitializer {

    /**
     * Initialises one plugin.
     *
     * @param plugin the plugin that was just constructed
     * @param loader the plugin's class loader
     * @param meta the plugin's metadata
     * @param archive the plugin's archive, which gives the plugin its file
     */
    void initialize(JavaPlugin plugin, ClassLoader loader, PluginMeta meta, PluginArchive archive);
}
