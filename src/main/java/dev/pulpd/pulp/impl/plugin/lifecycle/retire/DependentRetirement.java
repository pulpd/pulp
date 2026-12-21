package dev.pulpd.pulp.impl.plugin.lifecycle.retire;

import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;

import java.util.List;

/**
 * Deals with the plugins that cannot keep running when another plugin goes away, before its class
 * loader is closed.
 */
@FunctionalInterface
public interface DependentRetirement {

    /**
     * Disables the enabled dependents of a plugin and fails the loaded ones.
     *
     * @param gone the plugin that is going away
     * @param live the loaded and enabled plugins, in the order the dependents should be dealt with
     */
    void retire(ManagedPlugin gone, List<ManagedPlugin> live);
}
