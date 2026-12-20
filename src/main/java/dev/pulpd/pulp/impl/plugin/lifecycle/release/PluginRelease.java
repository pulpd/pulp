package dev.pulpd.pulp.impl.plugin.lifecycle.release;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;

/**
 * Lets go of a plugin's class loader.
 */
@FunctionalInterface
public interface PluginRelease {

    /**
     * Stops other plugins finding the loader's classes and closes the loader.
     *
     * @param loader the class loader of a plugin that is no longer in use
     */
    void release(PluginClassLoader loader);
}
