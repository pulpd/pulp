package dev.pulpd.pulp.impl.plugin.late.plan;

import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * Decides which plugins can be loaded after startup, and in what order.
 */
public interface LoadPlanner {

    /**
     * Lists the required dependencies of a plugin that are not among the live plugins, ignoring
     * case.
     *
     * @param candidate the plugin to check
     * @param live the plugins that are loaded or enabled
     * @return the names that are missing, as the plugin declares them
     */
    List<String> missing(PluginCandidate candidate, Collection<PluginCandidate> live);

    /**
     * Orders the plugins that can be loaded and explains why the others cannot.
     *
     * @param incoming the plugins to load
     * @param live the plugins that are loaded or enabled, which count towards dependencies
     * @param known tells whether a name is already taken
     * @return the load order and the failures, both holding incoming plugins only
     */
    SortResult plan(List<PluginCandidate> incoming, Collection<PluginCandidate> live, Predicate<String> known);
}
