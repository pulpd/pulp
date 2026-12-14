package dev.pulpd.pulp.impl.plugin.library.loader;

import java.util.Optional;

/**
 * The libraries of a plugin that has none.
 */
public final class NoLibraryClasses implements LibraryClasses {

    /**
     * Creates the empty libraries.
     */
    public NoLibraryClasses() {}

    /**
     * Finds nothing as there are no libraries.
     *
     * @param name the binary name of the class
     * @return always empty
     */
    @Override
    public Optional<Class<?>> find(String name) {
        return Optional.empty();
    }

    /**
     * Does nothing as there is nothing to close.
     */
    @Override
    public void close() {}
}
