package dev.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.jar.Manifest;

import org.jspecify.annotations.Nullable;

/**
 * Reads a plugin archive from a jar.
 */
public final class JarPluginArchive implements PluginArchive {
    private static final String MANIFEST = "META-INF/MANIFEST.MF";

    private final Path location;
    private final FileSystem zip;

    private JarPluginArchive(Path location, FileSystem zip) {
        this.location = location;
        this.zip = zip;
    }

    /**
     * Opens a jar for reading. The caller owns the result and must close it.
     *
     * @param location the jar's path
     * @return the open archive
     * @throws IOException if the file isn't a readable zip
     */
    public static JarPluginArchive open(Path location) throws IOException {
        try {
            return new JarPluginArchive(location, FileSystems.newFileSystem(location));
        } catch (ProviderNotFoundException e) {
            throw new IOException(location.getFileName() + " is not a readable zip", e);
        }
    }

    @Override
    public Path location() {
        return this.location;
    }

    @Override
    public boolean contains(String entryName) throws IOException {
        return Files.isRegularFile(entry(entryName));
    }

    @Override
    public @Nullable InputStream open(String entryName) throws IOException {
        Path entry = entry(entryName);
        return Files.isRegularFile(entry) ? Files.newInputStream(entry) : null;
    }

    @Override
    public @Nullable Manifest manifest() throws IOException {
        try (InputStream in = open(MANIFEST)) {
            return in == null ? null : new Manifest(in);
        }
    }

    /**
     * Closes the jar. Entries cannot be read afterwards.
     *
     * @throws IOException if the jar cannot be closed
     */
    @Override
    public void close() throws IOException {
        this.zip.close();
    }

    private Path entry(String entryName) throws IOException {
        if (!this.zip.isOpen())
            throw new IOException(this.location.getFileName() + " is closed");
        return this.zip.getPath(entryName);
    }

    @Override
    public String toString() {
        return "JarPluginArchive{" + this.location.getFileName() + "}";
    }
}
