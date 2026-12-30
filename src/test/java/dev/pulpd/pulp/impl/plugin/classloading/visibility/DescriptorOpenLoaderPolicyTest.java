package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class DescriptorOpenLoaderPolicyTest {

    @Mock
    private PluginMeta meta;

    private DescriptorOpenLoaderPolicy policy;

    @BeforeEach
    void setUp() {
        this.policy = new DescriptorOpenLoaderPolicy();
    }

    @Test
    void opensAPluginWhoseDescriptorIsOpen() {
        boolean open = this.policy.isOpen(new Descriptor(DescriptorKind.PAPER, this.meta, List.of(), true));

        assertTrue(open);
    }

    @Test
    void isolatesAPluginWhoseDescriptorIsNotOpen() {
        boolean open = this.policy.isOpen(new Descriptor(DescriptorKind.PAPER, this.meta, List.of(), false));

        assertFalse(open);
    }
}
