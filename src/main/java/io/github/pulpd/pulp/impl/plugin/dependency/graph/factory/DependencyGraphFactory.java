package io.github.pulpd.pulp.impl.plugin.dependency.graph.factory;

import java.util.Collection;

import io.github.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Builds the dependency graph for a set of plugins.
 */
@FunctionalInterface
public interface DependencyGraphFactory {

    /**
     * Builds the graph for a set of plugins.
     *
     * @param candidates the plugins to place, with unique names
     * @return the graph
     */
    DependencyGraph create(Collection<PluginCandidate> candidates);
}
