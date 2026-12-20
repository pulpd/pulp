package dev.pulpd.pulp.impl.plugin.lifecycle.dependents;

import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;

import java.util.Collection;
import java.util.Set;

/**
 * Finds the plugins that cannot safely keep running without another plugin.
 */
@FunctionalInterface
public interface DependentFinder {

    /**
     * Finds every plugin that must go when a plugin goes, directly or through other plugins. A
     * plugin that is not enabled yet must go only if it requires a plugin that is going. A plugin
     * that is enabled must go if it has a plugin that is going as a dependency (even an optional
     * one) or if a plugin that is going declared that it loads before it because it may already
     * use that plugin's classes.
     *
     * @param gone the plugin that is going away
     * @param loaded the plugins that are loaded or enabled
     * @param enabled the plugins that are enabled, which are also in {@code loaded}
     * @return the names of the plugins that must go, in order of {@code loaded}
     */
    Set<String> find(PluginCandidate gone, Collection<PluginCandidate> loaded, Collection<PluginCandidate> enabled);
}
