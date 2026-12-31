package dev.pulpd.pulp.impl.plugin.dependency.order;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import dev.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.check.MissingDependencyCheck;
import dev.pulpd.pulp.impl.plugin.dependency.graph.factory.DependencyGraphFactory;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.jspecify.annotations.Nullable;

/**
 * Sorts plugins so each loads after the plugins it waits for.
 *
 * <p>A plugin whose required dependency is missing fails and so do its dependents. A
 * cycle of optional dependencies is broken.
 */
public final class TopologicalSorter implements LoadOrderSorter {

    private final MissingDependencyCheck missing;
    private final DependencyGraphFactory graphs;
    private final NameKey keys;

    /**
     * Creates a sorter with lowercase name keys.
     *
     * @param missing finds the plugins whose required dependencies are absent
     * @param graphs builds the graph of plugins that remain
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public TopologicalSorter(MissingDependencyCheck missing, DependencyGraphFactory graphs) {
        this(missing, graphs, new LowerCaseNameKey());
    }

    /**
     * Creates a sorter with every dependency injected.
     *
     * @param missing finds the plugins whose required dependencies are absent
     * @param graphs builds the graph of plugins that remain
     * @param keys turns plugin names into graph keys
     */
    TopologicalSorter(MissingDependencyCheck missing, DependencyGraphFactory graphs, NameKey keys) {
        this.missing = missing;
        this.graphs = graphs;
        this.keys = keys;
    }

    @Override
    public SortResult sort(List<PluginCandidate> candidates) {
        List<LoadFailure> failures = new ArrayList<>(this.missing.find(candidates));
        Set<String> failed = new HashSet<>();
        failures.forEach(f -> failed.add(key(f.plugin())));
        DependencyGraph graph = this.graphs.create(
                candidates.stream().filter(c -> !failed.contains(key(c.name()))).toList());

        Set<String> waiting = new LinkedHashSet<>(graph.keys());
        List<PluginCandidate> order = new ArrayList<>();
        while (!waiting.isEmpty()) {
            String next = firstFree(graph, waiting, false);
            if (next == null) next = firstFree(graph, waiting, true);
            if (next == null) {
                for (String key : requiredCycleMembersAndDependents(graph, waiting)) {
                    waiting.remove(key);
                    failures.add(new LoadFailure(graph.candidate(key).name(), "circular required dependency"));
                }
                continue;
            }

            waiting.remove(next);
            order.add(graph.candidate(next));
        }
        return new SortResult(order, failures);
    }

    private String key(String name) {
        return this.keys.of(name);
    }

    /**
     * Finds the first waiting plugin that nothing still waiting blocks.
     *
     * @param graph the dependency graph
     * @param waiting the keys not yet placed
     * @param onlyRequired whether only required dependencies block
     * @return the key, or null when every one is blocked
     */
    private static @Nullable String firstFree(DependencyGraph graph, Set<String> waiting, boolean onlyRequired) {
        for (String key : waiting) {
            Set<String> blockers = onlyRequired ? graph.requires(key) : graph.loadsAfter(key);
            if (blockers.stream().noneMatch(waiting::contains)) return key;
        }
        return null;
    }

    /**
     * Finds the plugins that can never load: those in a cycle of required dependencies and those
     * that require one of them.
     *
     * @param graph the dependency graph
     * @param waiting the keys not yet placed
     * @return the keys that cannot load
     */
    private static Set<String> requiredCycleMembersAndDependents(DependencyGraph graph, Set<String> waiting) {
        Set<String> doomed = new LinkedHashSet<>();
        for (String key : waiting)
            if (reachesItself(graph, key, waiting)) doomed.add(key);
        boolean grew = true;
        while (grew) {
            grew = false;
            for (String key : waiting) {
                if (!doomed.contains(key) && graph.requires(key).stream().anyMatch(doomed::contains)) {
                    doomed.add(key);
                    grew = true;
                }
            }
        }
        return doomed;
    }

    /**
     * Checks whether a plugin's required dependencies lead back to it.
     *
     * @param graph the dependency graph
     * @param start the key to check
     * @param waiting the keys not yet placed
     * @return true if it is part of a cycle
     */
    private static boolean reachesItself(DependencyGraph graph, String start, Set<String> waiting) {
        Set<String> seen = new HashSet<>();
        List<String> stack = new ArrayList<>(graph.requires(start));
        while (!stack.isEmpty()) {
            String key = stack.removeLast();
            if (key.equals(start)) return true;
            if (waiting.contains(key) && seen.add(key)) stack.addAll(graph.requires(key));
        }
        return false;
    }
}
