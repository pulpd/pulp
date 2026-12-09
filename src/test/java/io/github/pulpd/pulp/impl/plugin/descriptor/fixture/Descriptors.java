package io.github.pulpd.pulp.impl.plugin.descriptor.fixture;

import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.papermc.paper.plugin.configuration.PluginMeta;

import static io.github.pulpd.pulp.fixture.Mocks.lenient;
import static org.mockito.Mockito.when;

/**
 * Builds mocked descriptors.
 */
public final class Descriptors {

    private Descriptors() {}

    /**
     * Creates a legacy descriptor with a name and dependencies.
     *
     * @param name the plugin's name
     * @param dependencies the declared dependencies
     * @return the mocked descriptor
     */
    public static Descriptor descriptor(String name, Dependency... dependencies) {
        PluginMeta meta = lenient(PluginMeta.class);
        when(meta.getName()).thenReturn(name);
        return new Descriptor(DescriptorKind.LEGACY, meta, List.of(dependencies));
    }
}
