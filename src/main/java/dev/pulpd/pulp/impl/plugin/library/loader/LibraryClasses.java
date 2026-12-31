package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.Closeable;
import java.io.IOException;
import java.net.URL;
import java.util.Enumeration;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * Finds the classes of one plugin's libraries.
 */
public interface LibraryClasses extends Closeable {

    /**
     * Finds a class in the plugin's libraries.
     *
     * @param name the binary name of the class
     * @return the class, or empty when no library has it
     */
    Optional<Class<?>> find(String name);

    /**
     * Finds a file in the plugin's library jars without asking their parent class loader.
     *
     * @param name the file's path inside a library jar
     * @return the URL of the first file found, or {@code null} when no library has it
     */
    @Nullable URL resource(String name);

    /**
     * Lists the files with a name in the plugin's library jars without asking their parent class
     * loader.
     *
     * @param name the file's path inside a library jar
     * @return the URLs of every file found, in library order
     * @throws IOException if a library jar cannot be read
     */
    Enumeration<URL> resources(String name) throws IOException;
}
