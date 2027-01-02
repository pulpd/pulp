package dev.pulpd.pulp.impl.plugin.manager.dependency;

import dev.pulpd.pulp.impl.plugin.declaration.DependencyReach;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import io.papermc.paper.plugin.configuration.PluginMeta;

/**
 * Answers from what the plugins declare, ignoring case.
 */
public final class DeclaredTransitiveDependencyCheck implements TransitiveDependencyCheck {

    private final DependencyReach reach;
    private final NameKey keys;

    /**
     * Creates a check.
     *
     * @param reach follows the joined dependencies
     * @param keys turns plugin names into comparable keys
     */
    public DeclaredTransitiveDependencyCheck(DependencyReach reach, NameKey keys) {
        this.reach = reach;
        this.keys = keys;
    }

    @Override
    public boolean isTransitive(PluginMeta plugin, PluginMeta dependency) {
        return this.reach.reaches(this.keys.of(plugin.getName()), this.keys.of(dependency.getName()));
    }
}
