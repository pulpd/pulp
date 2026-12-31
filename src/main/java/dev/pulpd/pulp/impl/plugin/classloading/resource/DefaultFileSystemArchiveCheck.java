package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.nio.file.FileSystems;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Compares an archive's file system with the JDK's default.
 */
public final class DefaultFileSystemArchiveCheck implements ArchiveDiskCheck {

    /**
     * Creates the check.
     */
    public DefaultFileSystemArchiveCheck() {}

    /**
     * Checks whether the archive's path belongs to the default file system.
     *
     * @param archive the archive to check
     * @return {@code true} if the archive is on the default file system
     */
    @Override
    public boolean isOnDefaultFileSystem(PluginArchive archive) {
        return archive.location().getFileSystem() == FileSystems.getDefault();
    }
}
