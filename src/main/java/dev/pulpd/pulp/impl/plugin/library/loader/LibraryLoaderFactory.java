package dev.pulpd.pulp.impl.plugin.library.loader;

import java.nio.file.Path;
import java.util.List;

/**
 * Creates the class loader of one plugin's libraries.
 */
@FunctionalInterface
public interface LibraryLoaderFactory {

    /**
     * Loads libraries in a class loader of their own.
     *
     * @param pluginName the plugin's name, used to name the class loader
     * @param jars the libraries' jar files
     * @return the plugin's libraries
     */
    LibraryClasses create(String pluginName, List<Path> jars);
}
