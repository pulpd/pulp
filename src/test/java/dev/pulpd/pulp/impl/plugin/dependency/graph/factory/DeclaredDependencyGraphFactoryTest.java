package dev.pulpd.pulp.impl.plugin.dependency.graph.factory;

import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static dev.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeclaredDependencyGraphFactoryTest {

    @Mock
    private DependencyGraph.Assembler assembler;

    @Mock
    private DependencyGraph graph;

    @Captor
    private ArgumentCaptor<Map<String, PluginCandidate>> nodes;

    @Captor
    private ArgumentCaptor<Map<String, Set<String>>> loadsAfter;

    @Captor
    private ArgumentCaptor<Map<String, Set<String>>> requires;

    private DeclaredDependencyGraphFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new DeclaredDependencyGraphFactory(NameKeys.lowerCase(), this.assembler);
        when(this.assembler.assemble(any(), any(), any())).thenReturn(this.graph);
    }

    private void captureAssembled() {
        verify(this.assembler).assemble(this.nodes.capture(), this.loadsAfter.capture(), this.requires.capture());
    }

    @Test
    void returnsTheAssembledGraph() {
        PluginCandidate a = candidate("A");

        DependencyGraph created = this.factory.create(List.of(a));

        assertSame(this.graph, created);
    }

    @Test
    void keysNodesByLowercaseNameInOrder() {
        PluginCandidate b = candidate("B");
        PluginCandidate a = candidate("A");

        this.factory.create(List.of(b, a));

        captureAssembled();
        assertEquals(List.of("b", "a"), List.copyOf(this.nodes.getValue().keySet()));
        assertSame(a, this.nodes.getValue().get("a"));
    }

    @Test
    void makesARequiredEarlierDependencyBothWaitAndRequire() {
        PluginCandidate a = candidate("A", dependency("B", true, DependencyPosition.BEFORE));
        PluginCandidate b = candidate("B");

        this.factory.create(List.of(a, b));

        captureAssembled();
        assertEquals(Set.of("b"), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of("b"), this.requires.getValue().get("a"));
    }

    @Test
    void makesTheOtherPluginWaitForALaterDependency() {
        PluginCandidate a = candidate("A", dependency("B", false, DependencyPosition.AFTER));
        PluginCandidate b = candidate("B");

        this.factory.create(List.of(a, b));

        captureAssembled();
        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of("a"), this.loadsAfter.getValue().get("b"));
    }

    @Test
    void addsNoEdgeForAnUnspecifiedPosition() {
        PluginCandidate a = candidate("A", dependency("B", true, DependencyPosition.UNSPECIFIED));
        PluginCandidate b = candidate("B");

        this.factory.create(List.of(a, b));

        captureAssembled();
        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of(), this.requires.getValue().get("a"));
    }

    @Test
    void ignoresAbsentPlugins() {
        PluginCandidate a = candidate("A", dependency("Gone", true, DependencyPosition.BEFORE));

        this.factory.create(List.of(a));

        captureAssembled();
        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of(), this.requires.getValue().get("a"));
    }

    @Test
    void ignoresSelfDependencies() {
        PluginCandidate a = candidate("A", dependency("a", true, DependencyPosition.BEFORE));

        this.factory.create(List.of(a));

        captureAssembled();
        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of(), this.requires.getValue().get("a"));
    }
}
