package dev.pulpd.pulp.impl.plugin.source;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;
import java.util.jar.Manifest;

import org.jspecify.annotations.Nullable;

/**
 * Gives read access to the files inside one plugin archive.
 */
public interface PluginArchive extends Closeable {

    /**
     * Returns where the archive is on disk.
     *
     * @return the archive's path, handed to the plugin as its file and used for its resources
     */
    Path location();

    /**
     * Returns where the archive is on disk as a URI.
     *
     * @return the archive's URI, used as the code source of plugin's classes
     */
    default URI locationUri() {
        return location().toUri();
    }

    /**
     * Checks whether the archive has an entry.
     *
     * @param entryName the entry's path inside the archive, such as {@code plugin.yml}
     * @return {@code true} if the entry exists and is a file
     * @throws IOException if the archive cannot be checked (e.g. if it is closed)
     */
    boolean contains(String entryName) throws IOException;

    /**
     * Opens one entry of the archive for streaming. The caller must close the stream.
     *
     * @param entryName the entry's path inside the archive
     * @return a stream over the entry's bytes, or {@code null} if the archive has no such entry
     * @throws IOException if the entry exists but cannot be opened
     */
    @Nullable InputStream open(String entryName) throws IOException;

    /**
     * Reads one entry of the archive whole for callers that need all its bytes at once.
     *
     * @param entryName the entry's path inside the archive
     * @return the entry's bytes, or {@code null} if the archive has no such entry
     * @throws IOException if the entry exists but cannot be read
     */
    default byte @Nullable [] read(String entryName) throws IOException {
        try (InputStream in = open(entryName)) {
            return in == null ? null : in.readAllBytes();
        }
    }

    /**
     * Reads the archive's manifest.
     *
     * @return the manifest, or {@code null} if the archive has none
     * @throws IOException if the manifest exists but cannot be read
     */
    @Nullable Manifest manifest() throws IOException;
}
