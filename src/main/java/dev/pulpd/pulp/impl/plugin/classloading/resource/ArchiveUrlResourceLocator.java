package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.jspecify.annotations.Nullable;

/**
 * Builds {@code pulp-archive:} URLs for files in a plugin archive.
 *
 * @implNote The URLs carry their own handler so that they work for jars on any file system and
 *           need no registered protocol. The file name is percent-encoded in the URL's path.
 */
public final class ArchiveUrlResourceLocator implements ResourceLocator {

    private static final String PROTOCOL = "pulp-archive";

    private final ArchiveHandlerFactory handlers;

    /**
     * Creates the locator.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public ArchiveUrlResourceLocator() {
        this(ArchiveUrlStreamHandler::new);
    }

    /**
     * Creates a locator with every dependency injected.
     *
     * @param handlers creates the handler that opens the URLs of one archive
     */
    ArchiveUrlResourceLocator(ArchiveHandlerFactory handlers) {
        this.handlers = handlers;
    }

    @Override
    public @Nullable URL locate(PluginArchive archive, String name) throws IOException {
        if (!archive.contains(name)) return null;
        try {
            return URL.of(new URI(PROTOCOL, null, "/" + name, null), this.handlers.create(archive));
        } catch (URISyntaxException e) {
            throw new IOException("Cannot build a URL for " + name, e);
        }
    }
}
