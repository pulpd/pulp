package dev.pulpd.pulp.impl.plugin.dependency.graph;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class DependencyGraphTest {

    private final PluginCandidate a = PluginCandidates.candidate("A");

    private final PluginCandidate b = PluginCandidates.candidate("B");

    private DependencyGraph graph;

    @BeforeEach
    void setUp() {
        Map<String, PluginCandidate> nodes = new LinkedHashMap<>();
        nodes.put("b", this.b);
        nodes.put("a", this.a);
        this.graph = new DependencyGraph(nodes, Map.of("a", Set.of("b"), "b", Set.of()),
                Map.of("a", Set.of(), "b", Set.of("a")));
    }

    @Test
    void listKeysInTheGivenOrder() {
        assertEquals(List.of("b", "a"), List.copyOf(this.graph.keys()));
    }

    @Test
    void getsACandidateByKey() {
        assertSame(this.a, this.graph.candidate("a"));
    }

    @Test
    void listsWhatAPluginWaitsFor() {
        assertEquals(Set.of("b"), this.graph.loadsAfter("a"));
    }

    @Test
    void listsWhatAPluginRequires() {
        assertEquals(Set.of("a"), this.graph.requires("b"));
    }
}
