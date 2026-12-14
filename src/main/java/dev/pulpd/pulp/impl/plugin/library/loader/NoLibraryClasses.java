package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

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
     * Finds no file, as there are no libraries.
     *
     * @param name the file's path inside a library jar
     * @return always {@code null}
     */
    @Override
    public @Nullable URL resource(String name) {
        return null;
    }
    /**
     * Lists no files, as there are no libraries.
     *
     * @param name the file's path inside a library jar
     * @return always an empty enumeration
     */
    @Override
    public Enumeration<URL> resources(String name) {
        return Collections.emptyEnumeration();
    }

    /**
     * Does nothing as there is nothing to close.
     */
    @Override
    public void close() {}
}
