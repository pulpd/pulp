package io.github.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import io.github.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import io.github.pulpd.pulp.impl.test.UnitTestIgnored;
import org.slf4j.Logger;

/**
 * Supplies every {@code .jar} file directly inside a folder
 */
public final class DirectoryPluginSource implements PluginSource {

    private final Path folder;
    private final Logger logger;
    private final ArchiveOpener opener;

    /**
     * Creates a source for one folder that opens each jar as a {@link JarPluginArchive}.
     *
     * @param folder the folder to list
     * @param logger where jars that cannot be opened are reported
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public DirectoryPluginSource(Path folder, Logger logger) {
        this(folder, logger, JarPluginArchive::open);
    }

    /**
     * Creates a source for one folder with every dependency injected.
     *
     * @param folder the folder to list
     * @param logger where jars that cannot be opened are reported
     * @param opener opens each jar found
     */
    DirectoryPluginSource(Path folder, Logger logger, ArchiveOpener opener) {
        this.folder = folder;
        this.logger = logger;
        this.opener = opener;
    }

    /**
     * Opens every jar in the folder in file name order.
     *
     * <p>Jars that cannot be opened are logged and skipped.
     *
     * @return the open archives
     * @throws IOException if the folder exists but cannot be listed
     */
    @Override
    public List<PluginArchive> open() throws IOException {
        if (!Files.isDirectory(this.folder)) return List.of();
        List<PluginArchive> archives = new ArrayList<>();
        try (Stream<Path> files = Files.list(this.folder)) {
            for (Path jar : files.filter(DirectoryPluginSource::isJar).sorted().toList()) {
                try {
                    archives.add(this.opener.open(jar));
                } catch (IOException e) {
                    this.logger.error("Could not open {}", jar.getFileName(), e);
                }
            }
        }
        return Collections.unmodifiableList(archives);
    }

    private static boolean isJar(Path file) {
        return Files.isRegularFile(file) && file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar");
    }
}
