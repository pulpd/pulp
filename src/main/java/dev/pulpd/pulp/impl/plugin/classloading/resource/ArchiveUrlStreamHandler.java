package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Opens plugin archive URLs for one archive on any FS.
 */
public final class ArchiveUrlStreamHandler extends URLStreamHandler {

    private final PluginArchive archive;
    private final ArchiveConnectionFactory connections;

    /**
     * Creates a handler that reads from an archive.
     *
     * @param archive the archive the URLs point into
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public ArchiveUrlStreamHandler(PluginArchive archive) {
        this(archive, ArchiveUrlConnection::new);
    }

    /**
     * Creates a handler with every dependency injected.
     *
     * @param archive the archive the URLs point into
     * @param connections creates the connections for one URL
     */
    ArchiveUrlStreamHandler(PluginArchive archive, ArchiveConnectionFactory connections) {
        this.archive = archive;
        this.connections = connections;
    }

    @Override
    protected URLConnection openConnection(URL url) {
        return this.connections.create(url, this.archive);
    }
}
