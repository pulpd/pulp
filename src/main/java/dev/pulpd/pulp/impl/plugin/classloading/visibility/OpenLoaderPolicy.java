package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;

/**
 * Decides whether other plugins may load classes from a plugin without declaring it as a dependency.
 */
@FunctionalInterface
public interface OpenLoaderPolicy {

    /**
     * Checks whether a plugin's classes are visible to every plugin that looks globally.
     *
     * @param descriptor the plugin's descriptor
     * @return {@code true} if the plugin is open, else {@code false} if only plugins
     *         joining its classpath may see it
     */
    boolean isOpen(Descriptor descriptor);
}
