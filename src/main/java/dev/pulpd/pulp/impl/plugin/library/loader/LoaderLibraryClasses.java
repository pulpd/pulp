package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.IOException;
import java.net.URLClassLoader;
import java.util.Optional;

/**
 * Finds the classes of a plugin's libraries in a class loader over their jar files.
 */
public final class LoaderLibraryClasses implements LibraryClasses {

    private final URLClassLoader loader;

    /**
     * Creates the libraries from the class loader that holds them.
     *
     * @param loader the class loader over the libraries' jar files
     */
    public LoaderLibraryClasses(URLClassLoader loader) {
        this.loader = loader;
    }

    /**
     * Finds a class in the libraries.
     *
     * @param name the binary name of the class
     * @return the class, or empty when no library has it
     */
    public Optional<Class<?>> find(String name) {
        try {
            return Optional.of(this.loader.loadClass(name));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * Closes the class loader, which releases the libraries' jar files.
     *
     * @throws IOException if the class loader cannot be closed
     */
    @Override
    public void close() throws IOException {
        this.loader.close();
    }
}
