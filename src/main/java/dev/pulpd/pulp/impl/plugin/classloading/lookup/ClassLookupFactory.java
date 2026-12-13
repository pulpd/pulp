package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;

/**
 * Creates the {@link ClassLookup} for one plugin.
 */
@FunctionalInterface
public interface ClassLookupFactory {

    /**
     * Creates the lookup a plugin uses to find classes in other plugins.
     *
     * @param descriptor the plugin's descriptor
     * @return the plugin's lookup
     */
    ClassLookup create(Descriptor descriptor);
}
