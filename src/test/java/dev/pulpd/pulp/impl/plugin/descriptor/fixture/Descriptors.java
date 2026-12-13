package dev.pulpd.pulp.impl.plugin.descriptor.fixture;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.papermc.paper.plugin.configuration.PluginMeta;

import static dev.pulpd.pulp.fixture.Mocks.lenient;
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
        return new Descriptor(DescriptorKind.LEGACY, meta, List.of(dependencies), true);
    }

    /**
     * Creates a Paper descriptor with a name and an open class loader setting.
     *
     * @param name the plugin's name
     * @param open whether the plugin's class loader is open
     * @return the mocked descriptor
     */
    public static Descriptor paper(String name, boolean open) {
        PluginMeta meta = lenient(PluginMeta.class);
        when(meta.getName()).thenReturn(name);
        return new Descriptor(DescriptorKind.PAPER, meta, List.of(), open);
    }
}
