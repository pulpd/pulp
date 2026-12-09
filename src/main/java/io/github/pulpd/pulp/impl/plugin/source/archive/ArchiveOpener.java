package io.github.pulpd.pulp.impl.plugin.source.archive;

import java.io.IOException;
import java.nio.file.Path;

import io.github.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Opens the file at a path as a plugin archive.
 */
@FunctionalInterface
public interface ArchiveOpener {

    /**
     * Opens one archive. The caller owns the result and must close it.
     *
     * @param location the archive's path.
     * @return the open archive
     * @throws IOException if the file cannot be opened as an archive
     */
    PluginArchive open(Path location) throws IOException;
}
