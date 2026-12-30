package dev.pulpd.pulp.impl.plugin.manager.dependency;

import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.lifecycle.PluginLifecycle;
import io.papermc.paper.plugin.configuration.PluginMeta;

import java.util.*;
import java.util.stream.Stream;

/**
 * Follows hard and soft dependencies through the plugins the lifecycle has loaded.
 *
 * <p>A dependency that is not loaded ends that branch of the search, and a cycle is
 * only walked once
 */
public final class LifecycleTransitiveDependencyCheck implements TransitiveDependencyCheck {

    private final PluginLifecycle lifecycle;
    private final NameKey keys;

    /**
     * Creates a check.
     *
     * @param lifecycle finds the loaded plugins by name
     * @param keys turns plugin names into comparable keys
     */
    public LifecycleTransitiveDependencyCheck(PluginLifecycle lifecycle, NameKey keys) {
        this.lifecycle = lifecycle;
        this.keys = keys;
    }

    @Override
    public boolean isTransitive(PluginMeta plugin, PluginMeta dependency) {
        String target = this.keys.of(dependency.getName());
        Set<String> seen = new HashSet<>();
        Deque<String> pending = new ArrayDeque<>(declared(plugin));

        String name;
        while ((name = pending.poll()) != null) {
            String key = this.keys.of(name);
            if (key.equals(target)) return true;
            if (seen.add(key)) this.lifecycle.plugin(name).ifPresent(found -> pending.addAll(declared(found.getPluginMeta())));
        }
        return false;
    }

    private static List<String> declared(PluginMeta meta) {
        return Stream.concat(meta.getPluginDependencies().stream(), meta.getPluginSoftDependencies().stream()).toList();
    }
}
