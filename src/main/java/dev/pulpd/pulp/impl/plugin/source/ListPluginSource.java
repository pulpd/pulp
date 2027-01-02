package dev.pulpd.pulp.impl.plugin.source;

import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import dev.pulpd.pulp.impl.plugin.source.check.JarCheck;
import dev.pulpd.pulp.impl.plugin.source.check.NamedJarCheck;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Supplies the jars among a given list of files.
 */
public final class ListPluginSource implements PluginSource {

    private final List<Path> files;
    private final Logger logger;
    private final ArchiveOpener opener;
    private final JarCheck jars;

    /**
     * Creates a source for some files that opens each jar as a {@link JarPluginArchive}.
     *
     * @param files the files to open
     * @param logger where jars that cannot be opened are reported
     */
    @UnitTestIgnored(reason = "only wires default dependencies")
    public ListPluginSource(List<Path> files, Logger logger) {
        this(files, logger, JarPluginArchive::open, new NamedJarCheck());
    }

    /**
     * Creates a source for some files with every dependency injected.
     *
     * @param files the files to open
     * @param logger where jars that cannot be opened are reported
     * @param opener opens each jar
     * @param jars tells which files are jars
     */
    ListPluginSource(List<Path> files, Logger logger, ArchiveOpener opener, JarCheck jars) {
        this.files = files;
        this.logger = logger;
        this.opener = opener;
        this.jars = jars;
    }

    /**
     * Opens every jar in the list, in the order given.
     *
     * <p>Files that are not jars are ignored, and jars that cannot be opened are logged and skipped.
     *
     * @return the open archives
     */
    @Override
    public List<PluginArchive> open() throws IOException {
        List<PluginArchive> archives = new ArrayList<>();
        for (Path file : this.files) {
            if (!this.jars.isJar(file)) continue;
            try {
                archives.add(this.opener.open(file));
            } catch (IOException e) {
                this.logger.error("Could not open {}", file.getFileName(), e);
            }
        }
        return Collections.unmodifiableList(archives);
    }
}
