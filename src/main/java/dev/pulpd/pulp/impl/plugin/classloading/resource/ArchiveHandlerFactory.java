package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URLStreamHandler;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Creates the URL handler that reads files from a plugin archive.
 */
@FunctionalInterface
public interface ArchiveHandlerFactory {

    /**
     * Creates a handler for one archive.
     *
     * @param archive the archive the handler reads from
     * @return a handler that opens the archive's files
     */
    URLStreamHandler create(PluginArchive archive);
}
