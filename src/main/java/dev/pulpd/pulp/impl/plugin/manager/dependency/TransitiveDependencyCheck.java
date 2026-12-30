package dev.pulpd.pulp.impl.plugin.manager.dependency;

import io.papermc.paper.plugin.configuration.PluginMeta;

/**
 * Answers whether one plugin depends on another through any chain of dependencies.
 */
@FunctionalInterface
public interface TransitiveDependencyCheck {

    /**
     * Checks whether a plugin needs another plugin, directly or through the plugins in
     * between.
     *
     * @param plugin the plugin that may depend on the other
     * @param dependency the plugin that may be depended on
     * @return true if {@code dependency} is a hard or soft dependency of {@code plugin},
     *         or one of its dependencies
     */
    boolean isTransitive(PluginMeta plugin, PluginMeta dependency);
}
