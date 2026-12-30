package dev.pulpd.pulp.impl.plugin.descriptor.fixture;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.papermc.paper.plugin.configuration.PluginMeta;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Builds mocked descriptors.
 */
public final class Descriptors {

    private Descriptors() {}

    /**
     * Creates a legacy descriptor with dependencies and nothing stubbed.
     *
     * @param dependencies the declared dependencies
     * @return the mocked descriptor
     */
    public static Descriptor descriptor(Dependency... dependencies) {
        return new Descriptor(DescriptorKind.LEGACY, mock(PluginMeta.class), List.of(dependencies), true);
    }

    /**
     * Creates a legacy descriptor with a name and dependencies.
     *
     * @param name the plugin's name
     * @param dependencies the declared dependencies
     * @return the mocked descriptor
     */
    public static Descriptor descriptor(String name, Dependency... dependencies) {
        Descriptor descriptor = descriptor(dependencies);
        when(descriptor.meta().getName()).thenReturn(name);
        return descriptor;
    }
}
