package dev.pulpd.pulp.impl.plugin.library.loader;

import java.net.URLClassLoader;

/**
 * Wraps a library class loader as the libraries of a plugin.
 */
@FunctionalInterface
public interface LibraryClassesConstructor {

    /**
     * Creates the libraries.
     *
     * @param loader the class loader over the libraries' jar files
     * @return the libraries
     */
    LibraryClasses create(URLClassLoader loader);
}
