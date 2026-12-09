package io.github.pulpd.pulp.impl.plugin.dependency.graph;

import java.util.Map;
import java.util.Set;

import io.github.pulpd.pulp.impl.plugin.dependency.graph.factory.DependencyGraphFactory;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Holds which plugins much load before which built from the dependencies the plugins declare
 *
 * <p>Plugins are keyed by a {@link io.github.pulpd.pulp.impl.plugin.key.NameKey NameKey}.
 */
public final class DependencyGraph {

    private final Map<String, PluginCandidate> nodes;
    private final Map<String, Set<String>> loadsAfter;
    private final Map<String, Set<String>> requires;

    /**
     * Creates a graph from edges that are already worked out. Use a {@link DependencyGraphFactory}
     * to build one from plugins.
     *
     * @param nodes every plugin, by key, in the order they were found
     * @param loadsAfter for each key, the keys of the plugins it waits for
     * @param requires for each key, the keys of the earlier plugins it cannot load without
     */
    public DependencyGraph(Map<String, PluginCandidate> nodes, Map<String, Set<String>> loadsAfter,
                           Map<String, Set<String>> requires) {
        this.nodes = nodes;
        this.loadsAfter = loadsAfter;
        this.requires = requires;
    }

    /**
     * Lists the plugins in the graph.
     *
     * @return plugin keys in the order the plugins were given
     */
    public Set<String> keys() {
        return this.nodes.keySet();
    }

    /**
     * Gets a plugin by key.
     *
     * @param key the plugin's key
     * @return the plugin
     */
    public PluginCandidate candidate(String key) {
        return this.nodes.get(key);
    }

    /**
     * Lists the plugins that must load before one plugin.
     *
     * @param key the plugin's key
     * @return the keys of every plugin it waits for
     */
    public Set<String> loadsAfter(String key) {
        return this.loadsAfter.get(key);
    }

    /**
     * Lists the plugins one plugin cannot load without
     *
     * @param key the plugin's key
     * @return the keys of its required earlier loading dependencies
     */
    public Set<String> requires(String key) {
        return this.requires.get(key);
    }

    /**
     * Creates a {@link DependencyGraph} from nodes and edges that are already worked out.
     */
    @FunctionalInterface
    public interface Assembler {

        /**
         * Creates the graph.
         *
         * @param nodes every plugin, by key, in the orders they were found
         * @param loadsAfter for each key, the keys of the plugins it waits for
         * @param requires for each key, the keys of the earlier plugins it cannot load without
         * @return the graph
         */
        DependencyGraph assemble(Map<String, PluginCandidate> nodes, Map<String, Set<String>> loadsAfter,
                                 Map<String, Set<String>> requires);
    }
}
