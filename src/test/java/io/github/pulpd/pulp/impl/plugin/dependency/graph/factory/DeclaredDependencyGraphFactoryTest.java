package io.github.pulpd.pulp.impl.plugin.dependency.graph.factory;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.dependency.graph.DependencyGraph;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.github.pulpd.pulp.impl.plugin.key.NameKey;
import io.github.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static io.github.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static io.github.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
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

    private void create(PluginCandidate... candidates) {
        assertSame(this.graph, this.factory.create(List.of(candidates)));
        verify(this.assembler).assemble(this.nodes.capture(), this.loadsAfter.capture(), this.requires.capture());
    }

    @Test
    void keysNodesByLowercaseNameInOrder() {
        PluginCandidate b = candidate("B");
        PluginCandidate a = candidate("A");

        create(b, a);

        assertEquals(List.of("b", "a"), List.copyOf(this.nodes.getValue().keySet()));
        assertSame(a, this.nodes.getValue().get("a"));
    }

    @Test
    void makesARequiredEarlierDependencyBothWaitAndRequire() {
        create(candidate("A", dependency("B", true, DependencyPosition.BEFORE)), candidate("B"));

        assertEquals(Set.of("b"), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of("b"), this.requires.getValue().get("a"));
    }

    @Test
    void makesTheOtherPluginWaitForALaterDependency() {
        create(candidate("A", dependency("B", false, DependencyPosition.AFTER)), candidate("B"));

        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of("a"), this.loadsAfter.getValue().get("b"));
    }

    @Test
    void addsNoEdgeForAnUnspecifiedPosition() {
        create(candidate("A", dependency("B", true, DependencyPosition.UNSPECIFIED)), candidate("B"));

        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of(), this.requires.getValue().get("a"));
    }

    @Test
    void ignoresAbsentPluginsAndSelfDependencies() {
        create(candidate("A", dependency("Gone", true, DependencyPosition.BEFORE),
                dependency("a", true, DependencyPosition.BEFORE)));

        assertEquals(Set.of(), this.loadsAfter.getValue().get("a"));
        assertEquals(Set.of(), this.requires.getValue().get("a"));
    }
}
