package io.github.pulpd.pulp.impl.plugin.dependency.graph.factory;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import io.github.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import io.github.pulpd.pulp.impl.plugin.key.NameKey;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import io.github.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Builds a dependency graph from the dependencies each plugin declares in its descriptor.
 *
 * <p>Dependencies on plugins that aren't in the set and on the plugin itself are ignored.
 */
public final class DeclaredDependencyGraphFactory implements DependencyGraphFactory {

    private final NameKey keys;
    private final DependencyGraph.Assembler graphs;

    /**
     * Creates the factory with lowercase name keys
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public DeclaredDependencyGraphFactory() {
        this(new LowerCaseNameKey(), DependencyGraph::new);
    }

    /**
     * Creates the factory with every dependency injected.
     *
     * @param keys turns plugin names into graph keys
     * @param graphs creates the graph once its edges are worked out
     */
    DeclaredDependencyGraphFactory(NameKey keys, DependencyGraph.Assembler graphs) {
        this.keys = keys;
        this.graphs = graphs;
    }

    @Override
    public DependencyGraph create(Collection<PluginCandidate> candidates) {
        Map<String, PluginCandidate> nodes = new LinkedHashMap<>();
        Map<String, Set<String>> loadsAfter = new HashMap<>();
        Map<String, Set<String>> requires = new HashMap<>();
        for (PluginCandidate candidate : candidates) {
            String self = key(candidate.name());
            nodes.put(self, candidate);
            loadsAfter.put(self, new HashSet<>());
            requires.put(self, new HashSet<>());
        }
        for (PluginCandidate candidate : candidates) {
            String self = key(candidate.name());
            for (Dependency dependency : candidate.descriptor().dependencies()) {
                String other = key(dependency.name());
                if (!nodes.containsKey(other) || other.equals(self)) continue;
                switch (dependency.position()) {
                    case BEFORE -> loadsAfter.get(self).add(other);
                    case AFTER -> loadsAfter.get(other).add(self);
                    case UNSPECIFIED -> {}
                }
                if (dependency.required() && dependency.position() == DependencyPosition.BEFORE)
                    requires.get(self).add(other);
            }
        }
        return this.graphs.assemble(nodes, loadsAfter, requires);
    }

    private String key(String name) {
        return this.keys.of(name);
    }
}
