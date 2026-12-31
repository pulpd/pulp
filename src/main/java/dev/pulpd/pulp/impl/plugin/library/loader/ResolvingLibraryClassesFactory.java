package dev.pulpd.pulp.impl.plugin.library.loader;

import java.nio.file.Path;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.library.coordinates.LibraryCoordinates;
import dev.pulpd.pulp.impl.plugin.library.resolve.LibraryPaths;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.slf4j.Logger;

/**
 * Reads a plugin's libraries, downloads them, and loads them in a class loader of their own.
 *
 * <p>Downloading can block on the network so callers must create the libraries before the plugin's
 * class loader is registered and with no lock held.
 *
 * @implNote Plugins without libraries get the shared empty libraries without starting a download.
 */
public final class ResolvingLibraryClassesFactory implements LibraryClassesFactory {

    private final LibraryCoordinates coordinates;
    private final LibraryPaths paths;
    private final LibraryLoaderFactory loaders;
    private final LibraryClasses none;
    private final Logger logger;

    /**
     * Creates a factory from its dependencies.
     *
     * @param coordinates reads the libraries a plugin asks for
     * @param paths downloads the libraries
     * @param loaders loads the downloaded libraries in a class loader
     * @param none the libraries of a plugin that asks for none
     * @param logger tells the server's log that libraries are being loaded
     */
    public ResolvingLibraryClassesFactory(LibraryCoordinates coordinates, LibraryPaths paths, LibraryLoaderFactory loaders, LibraryClasses none, Logger logger) {
        this.coordinates = coordinates;
        this.paths = paths;
        this.loaders = loaders;
        this.none = none;
        this.logger = logger;
    }

    /**
     * Downloads and loads the libraries a plugin asks for.
     *
     * @param meta the plugin's metadata
     * @return the plugin's libraries, which the caller must close
     * @throws io.papermc.paper.plugin.loader.library.LibraryLoadingException if a library cannot
     *         be downloaded or loaded
     */
    @Override
    public LibraryClasses create(PluginMeta meta) {
        List<String> wanted = this.coordinates.of(meta);
        if (wanted.isEmpty()) return this.none;
        this.logger.info("[{}] Loading {} libraries... please wait", meta.getName(), wanted.size());
        List<Path> jars = this.paths.resolve(wanted);
        return this.loaders.create(meta.getName(), jars);
    }
}
