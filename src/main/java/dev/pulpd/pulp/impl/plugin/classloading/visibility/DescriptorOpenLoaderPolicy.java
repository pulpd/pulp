package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;

/**
 * Opens a plugin's class loader when its descriptor says to.
 *
 * @apiNote {@code plugin.yml} plugins are always open. {@code paper-plugin.yml} plugins are
 *          only open with {@code has-open-classloader: true}
 */
public final class DescriptorOpenLoaderPolicy implements OpenLoaderPolicy {

    /**
     * Creates the policy.
     */
    public DescriptorOpenLoaderPolicy() {}

    @Override
    public boolean isOpen(Descriptor descriptor) {
        return descriptor.openClassLoader();
    }
}
