package dev.pulpd.pulp.impl.plugin.source.factory;

import dev.pulpd.pulp.impl.plugin.source.PluginSource;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.List;

/**
 * Creates the {@link PluginSource} for a list of files.
 */
@FunctionalInterface
public interface FileSourceFactory {

    /**
     * Creates a source that supplies jars among some files.
     *
     * @param files the files to read
     * @param logger where jars that cannot be opened are reported
     * @return the source
     */
    PluginSource create(List<Path> files, Logger logger);
}
