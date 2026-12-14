package dev.pulpd.pulp.impl.plugin.library.loader;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.loader.library.LibraryLoadingException;

/**
 * Creates the libraries of a plugin.
 */
@FunctionalInterface
public interface LibraryClassesFactory {

    /**
     * Downloads and loads the libraries a plugin asks for.
     *
     * @param meta the plugin's metadata
     * @return the plugin's libraries, which the caller must close
     * @throws LibraryLoadingException if a library cannot be downloaded or loaded
     */
    LibraryClasses create(PluginMeta meta);
}
