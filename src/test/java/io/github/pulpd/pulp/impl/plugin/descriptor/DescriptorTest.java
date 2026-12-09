package io.github.pulpd.pulp.impl.plugin.descriptor;

import java.util.ArrayList;
import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DescriptorTest {

    @Mock
    private PluginMeta meta;

    private final Dependency dependency = Dependencies.dependency("Economy", true, DependencyPosition.AFTER);

    @Test
    void takesItsNameFromTheMetadata() {
        when(this.meta.getName()).thenReturn("Shop");

        assertEquals("Shop", new Descriptor(DescriptorKind.LEGACY, this.meta, List.of()).name());
    }

    @Test
    void copiesTheDependencies() {
        List<Dependency> dependencies = new ArrayList<>(List.of(this.dependency));

        Descriptor descriptor = new Descriptor(DescriptorKind.PAPER, this.meta, dependencies);
        dependencies.clear();

        assertEquals(List.of(this.dependency), descriptor.dependencies());
    }

    @Test
    void rejectsAMissingKindOrMeta() {
        assertThrows(NullPointerException.class, () -> new Descriptor(null, this.meta, List.of()));
        assertThrows(NullPointerException.class, () -> new Descriptor(DescriptorKind.LEGACY, null, List.of()));
    }
}
