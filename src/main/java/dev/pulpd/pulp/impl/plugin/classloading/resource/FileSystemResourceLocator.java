package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.IOException;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.jspecify.annotations.Nullable;

/**
 * Gives a file a {@code jar:} URL when its archive is on the default file system and an archive
 * URL otherwise.
 *
 * @apiNote Plugins on a normal disk see the same URLs as on Paper, while archives on other file
 *          systems (which cannot have a {@code jar:} URL) still work.
 */
public final class FileSystemResourceLocator implements ResourceLocator {

    private final ArchiveDiskCheck disk;
    private final ResourceLocator onDisk;
    private final ResourceLocator elsewhere;

    /**
     * Creates a locator that uses {@code jar:} URLs on the default file system and archive
     * URLs elsewhere.
     */
    public FileSystemResourceLocator() {
        this(new DefaultFileSystemArchiveCheck(), new JarUrlResourceLocator(), new ArchiveUrlResourceLocator());
    }

    /**
     * Creates a locator from its dependencies/
     *
     * @param disk tells whether an archive is on the default file system
     * @param onDisk builds the URL of a file in an archive on the default file system
     * @param elsewhere builds the URL of a file in any other archive
     */
    FileSystemResourceLocator(ArchiveDiskCheck disk, ResourceLocator onDisk, ResourceLocator elsewhere) {
        this.disk = disk;
        this.onDisk = onDisk;
        this.elsewhere = elsewhere;
    }

    /**
     * Builds the URL of a file in the archive in the form that suits the archive's file system.
     *
     * @param archive the archive that may hold the file
     * @param name the file's path inside the archive
     * @return the file's URL, or {@code null} if the archive does not have the file
     * @throws IOException if the archive cannot be checked, or the URL cannot be built
     */
    @Override
    public @Nullable URL locate(PluginArchive archive, String name) throws IOException {
        ResourceLocator chosen = this.disk.isOnDefaultFileSystem(archive) ? this.onDisk : this.elsewhere;
        return chosen.locate(archive, name);
    }
}
