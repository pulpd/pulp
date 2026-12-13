package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Reads the file a plugin archive URL names straight from the archive.
 *
 * @apiNote Nothing is cached and no {@code JarFile} is opened, so a jar is never locked by
 *          one of these URLs. Jars on the default file system get {@code jar:} URLs instead,
 *          which the JDK does cache.
 */
public final class ArchiveUrlConnection extends URLConnection {

    private final PluginArchive archive;

    /**
     * Creates a connection to one file in an archive
     *
     * @param url     the file's URL; its path is the file's percent-encoded path inside the archive
     *                with a leading slash
     * @param archive the archive to read from
     */
    public ArchiveUrlConnection(URL url, PluginArchive archive) {
        super(url);
        this.archive = archive;
    }

    @Override
    public void connect() {
        this.connected = true;
    }

    /**
     * Opens the file for reading. The caller must close the stream.
     *
     * @return a stream over the file's bytes
     * @throws FileNotFoundException if the archive has no such file
     * @throws IOException           if the file cannot be opened
     */
    @Override
    public InputStream getInputStream() throws IOException {
        connect();
        String entry = this.entryName();
        InputStream in = this.archive.open(entry);
        if (in == null) throw new FileNotFoundException(entry);
        return in;
    }

    private String entryName() throws IOException {
        try {
            return this.url.toURI().getPath().substring(1);
        } catch (URISyntaxException e) {
            throw new IOException("Not an archive URL: " + this.url, e);
        }
    }
}
