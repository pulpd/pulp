package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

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
     * Finds a file in the library jars of the class loader, leaving out its parent.
     *
     * @param name the file's path inside a library jar
     * @return the URL of the first file found, or {@code null} when no library has it
     */
    @Override
    public @Nullable URL resource(String name) {
        return this.loader.findResource(name);
    }

    /**
     * Lists the files with a name in the library jars of the class loader, leaving out its parent.
     *
     * @param name the file's path inside a library jar
     * @return the URLs of every file found, in library order
     * @throws IOException if a library jar cannot be read
     */
    @Override
    public Enumeration<URL> resources(String name) throws IOException {
        return this.loader.findResources(name);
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
