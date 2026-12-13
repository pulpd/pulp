package dev.pulpd.pulp.impl.plugin.classloading.factory;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Creates the class loader for one plugin.
 */
@FunctionalInterface
public interface PluginClassLoaderFactory {

    /**
     * Creates a class loader that areads the candidate's archive.
     *
     * @param candidate the plugin and its open archive
     * @return the class loader; the caller closes it to close the archive
     */
    PluginClassLoader create(PluginCandidate candidate);
}
