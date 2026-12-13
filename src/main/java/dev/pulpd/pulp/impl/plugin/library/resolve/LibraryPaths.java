package dev.pulpd.pulp.impl.plugin.library.resolve;

import java.nio.file.Path;
import java.util.List;

/**
 * Turns library coordinates into jar files on disk.
 */
@FunctionalInterface
public interface LibraryPaths {

    /**
     * Finds the jar of every library and of every library they need, downloading what is missing.
     *
     * @param coordinates the Maven coordinates of the libraries
     * @return the jar files, which stay where they are
     * @throws io.papermc.paper.plugin.loader.library.LibraryLoadingException if a coordinate is invalid or a
     *                                                                        library cannot be downloaded
     */
    List<Path> resolve(List<String> coordinates);
}
