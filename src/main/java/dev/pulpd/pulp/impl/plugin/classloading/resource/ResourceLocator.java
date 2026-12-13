package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.IOException;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.jspecify.annotations.Nullable;

/**
 * Turns a file inside a plugin archive into a URL a plugin can open.
 */
@FunctionalInterface
public interface ResourceLocator {

    /**
     * Finds a file in a plugin archive.
     *
     * @param archive the plugin's archive
     * @param name the file's path inside the archive, such as {@code config.yml}
     * @return a URL for the file, or {@code null} if the archive has no such file or the archive's
     *         file system cannot be reached by URL
     * @throws IOException if the archive cannot be checked
     */
    @Nullable URL locate(PluginArchive archive, String name) throws IOException;
}
