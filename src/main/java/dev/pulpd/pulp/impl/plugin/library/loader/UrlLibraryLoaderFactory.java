package dev.pulpd.pulp.impl.plugin.library.loader;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.List;

import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import io.papermc.paper.plugin.loader.library.LibraryLoadingException;

/**
 * Loads libraries in a {@link URLClassLoader} over their jar files.
 *
 * @apiNote Library jars live in Maven's local repository on the default file system so each file
 *          can be turned into a URL. A library class that the parent class loader also has is
 *          taken from the parent
 */
public final class UrlLibraryLoaderFactory implements LibraryLoaderFactory {

    private final ClassLoader parent;
    private final LibraryClassesConstructor constructor;

    /**
     * Creates a factory whose class loader wrap their libraries in a {@link LoaderLibraryClasses}.
     *
     * @param parent the parent of every library class loader (normally the
     *               {@code FilteringClassLoader}).
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public UrlLibraryLoaderFactory(ClassLoader parent) {
        this(parent, LoaderLibraryClasses::new);
    }

    /**
     * Creates a factory from its dependencies.
     *
     * @param parent the parent of each library class loader
     * @param constructor wraps a library class loader as the plugin's libraries
     */
    UrlLibraryLoaderFactory(ClassLoader parent, LibraryClassesConstructor constructor) {
        this.parent = parent;
        this.constructor = constructor;
    }

    /**
     * Loads the libraries in a class loader named after the plugin.
     *
     * @param pluginName the plugin's name
     * @param jars the libraries' jar files
     * @return the plugin's libraries
     * @throws io.papermc.paper.plugin.loader.library.LibraryLoadingException if a jar file cannot
     *                                                                        be turned into a URL
     */
    @Override
    public LibraryClasses create(String pluginName, List<Path> jars) {
        URL[] urls = new URL[jars.size()];
        for (int i = 0; i < urls.length; i++) urls[i] = urlOf(jars.get(i));
        return this.constructor.create(new URLClassLoader(pluginName + "-libraries", urls, this.parent));
    }

    private static URL urlOf(Path jar) {
        try {
            return jar.toUri().toURL();
        } catch (MalformedURLException e) {
            throw new LibraryLoadingException("Cannot load library " + jar, e);
        }
    }
}
