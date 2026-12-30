package dev.pulpd.pulp.impl.plugin.dependency.graph;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class DependencyGraphTest {

    private PluginCandidate a;

    private PluginCandidate b;

    private DependencyGraph graph;

    @BeforeEach
    void setUp() {
        this.a = PluginCandidates.candidate();
        this.b = PluginCandidates.candidate();
        Map<String, PluginCandidate> nodes = new LinkedHashMap<>();
        nodes.put("b", this.b);
        nodes.put("a", this.a);
        this.graph = new DependencyGraph(nodes, Map.of("a", Set.of("b"), "b", Set.of()),
                Map.of("a", Set.of(), "b", Set.of("a")));
    }

    @Test
    void listKeysInTheGivenOrder() {
        Set<String> keys = this.graph.keys();

        assertEquals(List.of("b", "a"), List.copyOf(keys));
    }

    @Test
    void getsACandidateByKey() {
        PluginCandidate found = this.graph.candidate("a");

        assertSame(this.a, found);
    }

    @Test
    void listsWhatAPluginWaitsFor() {
        Set<String> loadsAfter = this.graph.loadsAfter("a");

        assertEquals(Set.of("b"), loadsAfter);
    }

    @Test
    void listsWhatAPluginRequires() {
        Set<String> requires = this.graph.requires("b");

        assertEquals(Set.of("a"), requires);
    }
}
