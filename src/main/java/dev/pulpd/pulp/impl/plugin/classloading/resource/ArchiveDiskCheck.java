package dev.pulpd.pulp.impl.plugin.classloading.resource;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Tells whether a plugin archive is a file on the default file system.
 */
@FunctionalInterface
public interface ArchiveDiskCheck {

    /**
     * Checks where the archive is.
     *
     * @param archive the archive to check
     * @return {@code true} if the archive is on the default file system, where the JDK
     *         can open it by URL
     */
    boolean isOnDefaultFileSystem(PluginArchive archive);
}
