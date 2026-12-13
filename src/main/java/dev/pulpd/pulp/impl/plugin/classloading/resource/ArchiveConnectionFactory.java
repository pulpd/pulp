package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URL;
import java.net.URLConnection;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Creates the connection that reads one file from a plugin archive.
 */
@FunctionalInterface
public interface ArchiveConnectionFactory {

    /**
     * Creates a connection for one file.
     *
     * @param url the URL of the file
     * @param archive the archive that holds the file
     * @return a connection that reads the file
     */
    URLConnection create(URL url, PluginArchive archive);
}
