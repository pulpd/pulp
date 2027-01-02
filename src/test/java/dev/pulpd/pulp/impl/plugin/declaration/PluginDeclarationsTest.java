package dev.pulpd.pulp.impl.plugin.declaration;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PluginDeclarationsTest {

    private PluginDeclarations declarations;

    @BeforeEach
    void setUp() {
        this.declarations = new PluginDeclarations(NameKeys.lowerCase());
    }

    @Test
    void recordsTheDependenciesThatJoinTheClasspath() {
        PluginCandidate shop = PluginCandidates.candidate("Shop",
                new Dependency("Vault", true, DependencyPosition.BEFORE, true),
                new Dependency("Map", false, DependencyPosition.BEFORE, true),
                new Dependency("Apart", true, DependencyPosition.BEFORE, false));
        this.declarations.declare(List.of(shop));

        DeclarationSnapshot snapshot = this.declarations.snapshot();

        assertEquals(new Declaration("shop", List.of("vault", "map")), snapshot.byKey().get("shop"));
    }

    @Test
    void keepsEarlierPluginsWhenMoreAreDeclared() {
        PluginCandidate core = PluginCandidates.candidate("Core");
        PluginCandidate shop = PluginCandidates.candidate("Shop");
        this.declarations.declare(List.of(core));
        this.declarations.declare(List.of(shop));

        DeclarationSnapshot snapshot = this.declarations.snapshot();

        assertEquals(Set.of("core", "shop"), snapshot.byKey().keySet());
    }

    @Test
    void leavesAnEarlierSnapshotAsItWas() {
        PluginCandidate core = PluginCandidates.candidate("Core");
        DeclarationSnapshot earlier = this.declarations.snapshot();

        this.declarations.declare(List.of(core));

        assertEquals(Map.of(), earlier.byKey());
    }

    @Test
    void forgetsEveryPluginWhenCleared() {
        PluginCandidate core = PluginCandidates.candidate("Core");
        this.declarations.declare(List.of(core));
        this.declarations.clear();

        DeclarationSnapshot snapshot = this.declarations.snapshot();

        assertEquals(Map.of(), snapshot.byKey());
    }
}
