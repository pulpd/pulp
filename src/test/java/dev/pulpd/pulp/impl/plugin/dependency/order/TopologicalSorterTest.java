package dev.pulpd.pulp.impl.plugin.dependency.order;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.check.MissingDependencyCheck;
import dev.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import dev.pulpd.pulp.impl.plugin.dependency.graph.factory.DependencyGraphFactory;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import static dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

@ExtendWith(MockitoExtension.class)
class TopologicalSorterTest {

    private PluginCandidate a = candidate("A");

    private PluginCandidate b = candidate("B");

    @Mock
    private MissingDependencyCheck missing;

    @Mock
    private DependencyGraphFactory graphs;

    @Mock
    private DependencyGraph graph;

    private TopologicalSorter sorter;

    @BeforeEach
    void setUp() {
        this.a = candidate("A");
        this.b = candidate("B");
        this.sorter = new TopologicalSorter(this.missing, this.graphs, NameKeys.lowerCase());
    }

    private void arrange(List<PluginCandidate> candidates, List<LoadFailure> missing, List<PluginCandidate> remaining,
                         String... keys) {
        when(this.missing.find(candidates)).thenReturn(missing);
        when(this.graphs.create(remaining)).thenReturn(this.graph);
        when(this.graph.keys()).thenReturn(new LinkedHashSet<>(List.of(keys)));
    }

    private void node(String key, PluginCandidate candidate, Set<String> loadsAfter) {
        when(this.graph.candidate(key)).thenReturn(candidate);
        when(this.graph.loadsAfter(key)).thenReturn(loadsAfter);
    }

    @Test
    public void keepsTheFoundOrderWhenNothingWaits() {
        PluginCandidate c = candidate("C");
        List<PluginCandidate> candidates = List.of(this.a, this.b, c);
        arrange(candidates, List.of(), candidates, "a", "b", "c");
        node("a", this.a, Set.of());
        node("b", this.b, Set.of());
        node("c", c, Set.of());

        SortResult result = this.sorter.sort(candidates);

        assertEquals(candidates, result.order());
        assertEquals(List.of(), result.failures());
    }

    @Test
    void loadsAPluginAfterThoseItWaitsFor() {
        PluginCandidate c = candidate("C");
        List<PluginCandidate> candidates = List.of(this.a, this.b, c);
        arrange(candidates, List.of(), candidates, "a", "b", "c");
        node("a", this.a, Set.of("c"));
        node("b", this.b, Set.of());
        node("c", c, Set.of("b"));


        SortResult result = this.sorter.sort(candidates);

        assertEquals(List.of(this.b, c, this.a), result.order());
    }

    @Test
    void leavesPluginsWithMissingDependenciesOutOfTheGraph() {
        LoadFailure failure = new LoadFailure("A", "missing dependency");
        List<PluginCandidate> candidates = List.of(this.a, this.b);
        arrange(candidates, List.of(failure), List.of(this.b), "b");
        node("b", this.b, Set.of());

        SortResult result = this.sorter.sort(candidates);

        assertEquals(List.of(this.b), result.order());
        assertEquals(List.of(failure), result.failures());
    }

    @Test
    void breaksAnOptionalCycleByRequiredEdgesOnly() {
        List<PluginCandidate> candidates = List.of(this.a, this.b);
        arrange(candidates, List.of(), candidates, "a", "b");
        node("a", this.a, Set.of("b"));
        node("b", this.b, Set.of("a"));
        when(this.graph.requires("a")).thenReturn(Set.of("b"));
        when(this.graph.requires("b")).thenReturn(Set.of());

        SortResult result = this.sorter.sort(candidates);

        assertEquals(List.of(this.b, this.a), result.order());
    }

    @Test
    void failsARequiredCycleAndItsDependents() {
        PluginCandidate c = candidate("C");
        LoadFailure cycleA = new LoadFailure("A", "circular required dependency");
        LoadFailure cycleB = new LoadFailure("B", "circular required dependency");
        LoadFailure dependent = new LoadFailure("C", "circular required dependency");
        List<PluginCandidate> candidates = List.of(this.a, this.b, c);
        arrange(candidates, List.of(), candidates, "a", "b", "c");
        node("a", this.a, Set.of("b"));
        node("b", this.b, Set.of("a"));
        node("c", c, Set.of("a"));
        when(this.graph.requires("a")).thenReturn(Set.of("b"));
        when(this.graph.requires("b")).thenReturn(Set.of("a"));
        when(this.graph.requires("c")).thenReturn(Set.of("a"));

        SortResult result = this.sorter.sort(candidates);

        assertEquals(List.of(), result.order());
        assertEquals(List.of(cycleA, cycleB, dependent), result.failures());
    }
}
