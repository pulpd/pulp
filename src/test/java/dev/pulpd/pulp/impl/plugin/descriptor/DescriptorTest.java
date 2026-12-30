package dev.pulpd.pulp.impl.plugin.descriptor;

import java.util.ArrayList;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies;
import io.papermc.paper.plugin.configuration.PluginMeta;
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
        Descriptor descriptor = new Descriptor(DescriptorKind.LEGACY, this.meta, List.of(), true);

        String name = descriptor.name();

        assertEquals("Shop", name);
    }

    @Test
    void copiesTheDependencies() {
        List<Dependency> dependencies = new ArrayList<>(List.of(this.dependency));
        Descriptor descriptor = new Descriptor(DescriptorKind.PAPER, this.meta, dependencies, false);
        dependencies.clear();

        List<Dependency> copied = descriptor.dependencies();

        assertEquals(List.of(this.dependency), copied);
    }

    @Test
    void rejectsAMissingKind() {
        assertThrows(NullPointerException.class, () -> new Descriptor(null, this.meta, List.of(), true));
    }

    @Test
    void rejectsAMissingMeta() {
        assertThrows(NullPointerException.class, () -> new Descriptor(DescriptorKind.LEGACY, null, List.of(), true));
    }
}
