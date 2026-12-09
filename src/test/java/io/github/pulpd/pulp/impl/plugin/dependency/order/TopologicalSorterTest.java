package io.github.pulpd.pulp.impl.plugin.dependency.order;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import io.github.pulpd.pulp.impl.plugin.dependency.check.MissingDependencyCheck;
import io.github.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import io.github.pulpd.pulp.impl.plugin.dependency.graph.factory.DependencyGraphFactory;
import io.github.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import static io.github.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

@ExtendWith(MockitoExtension.class)
class TopologicalSorterTest {

    private final PluginCandidate a = candidate("A");

    private final PluginCandidate b = candidate("B");

    private final PluginCandidate c = candidate("C");

    @Mock
    private MissingDependencyCheck missing;
    @Mock
    private DependencyGraphFactory graphs;

    private SortResult result;

    private TopologicalSorter sorter;

    @BeforeEach
    void setUp() {
        this.sorter = new TopologicalSorter(this.missing, this.graphs, NameKeys.lowerCase());
    }

    private static DependencyGraph graph(List<PluginCandidate> candidates, Map<String, Set<String>> loadsAfter,
                                         Map<String, Set<String>> requires) {
        DependencyGraph graph = mock(DependencyGraph.class, withSettings().strictness(Strictness.LENIENT));
        Map<String, PluginCandidate> nodes = new LinkedHashMap<>();
        candidates.forEach(candidate -> nodes.put(candidate.name().toLowerCase(Locale.ROOT), candidate));
        when(graph.keys()).thenReturn(new LinkedHashSet<>(nodes.keySet()));
        nodes.forEach((key, candidate) -> {
            when(graph.candidate(key)).thenReturn(candidate);
            when(graph.loadsAfter(key)).thenReturn(loadsAfter.getOrDefault(key, Set.of()));
            when(graph.requires(key)).thenReturn(requires.getOrDefault(key, Set.of()));
        });
        return graph;
    }

    private void sort(List<PluginCandidate> candidates, List<LoadFailure> missing, List<PluginCandidate> remaining,
                      Map<String, Set<String>> loadsAfter, Map<String, Set<String>> requires) {
        when(this.missing.find(candidates)).thenReturn(missing);
        DependencyGraph graph = graph(remaining, loadsAfter, requires);
        when(this.graphs.create(remaining)).thenReturn(graph);
        this.result = this.sorter.sort(candidates);
    }

    @Test
    public void keepsTheFoundOrderWhenNothingWaits() {
        List<PluginCandidate> candidates = List.of(this.a, this.b, this.c);

        sort(candidates, List.of(), candidates, Map.of(), Map.of());

        assertEquals(candidates, this.result.order());
        assertEquals(List.of(), this.result.failures());
    }

    @Test
    void loadsAPluginAfterThoseItWaitsFor() {
        List<PluginCandidate> candidates = List.of(this.a, this.b, this.c);

        sort(candidates, List.of(), candidates, Map.of("a", Set.of("c"), "c", Set.of("b")), Map.of());

        assertEquals(List.of(this.b, this.c, this.a), this.result.order());
    }

    @Test
    void leavesPluginsWithMissingDependenciesOutOfTheGraph() {
        LoadFailure failure = new LoadFailure("A", "missing dependency");

        sort(List.of(this.a, this.b), List.of(failure), List.of(this.b), Map.of(), Map.of());

        assertEquals(List.of(this.b), this.result.order());
        assertEquals(List.of(failure), this.result.failures());
    }

    @Test
    void breaksAnOptionalCycleByRequiredEdgesOnly() {
        List<PluginCandidate> candidates = List.of(this.a, this.b);

        sort(candidates, List.of(), candidates, Map.of("a", Set.of("b"), "b", Set.of("a")), Map.of("a", Set.of("b")));

        assertEquals(List.of(this.b, this.a), this.result.order());
    }

    @Test
    void failsARequiredCycleAndItsDependents() {
        LoadFailure cycleA = new LoadFailure("A", "circular required dependency");
        LoadFailure cycleB = new LoadFailure("B", "circular required dependency");
        LoadFailure dependent = new LoadFailure("C", "circular required dependency");
        List<PluginCandidate> candidates = List.of(this.a, this.b, this.c);
        Map<String, Set<String>> edges = Map.of("a", Set.of("b"), "b", Set.of("a"), "c", Set.of("a"));

        sort(candidates, List.of(), candidates, edges, edges);

        assertEquals(List.of(), this.result.order());
        assertEquals(List.of(cycleA, cycleB, dependent), this.result.failures());
    }
}
