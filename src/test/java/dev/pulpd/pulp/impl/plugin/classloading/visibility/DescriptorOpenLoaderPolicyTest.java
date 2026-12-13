package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DescriptorOpenLoaderPolicyTest {

    private final DescriptorOpenLoaderPolicy policy = new DescriptorOpenLoaderPolicy();

    @Test
    void opensAPluginWhoseDescriptorIsOpen() {
        assertTrue(this.policy.isOpen(Descriptors.paper("Shop", true)));
    }

    @Test
    void isolatesAPluginWhoseDescriptorIsNotOpen() {
        assertFalse(this.policy.isOpen(Descriptors.paper("Shop", false)));
    }
}
