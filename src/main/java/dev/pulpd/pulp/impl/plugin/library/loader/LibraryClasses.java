package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.Closeable;
import java.util.Optional;

/**
 * Finds the classes of one plugin's libraries.
 */
public interface LibraryClasses extends Closeable {

    /**
     * Finds a class in the plugin's libraries
     *
     * @param name the binary name of the class
     * @return the class, or empty when no library has it
     */
    Optional<Class<?>> find(String name);
}
