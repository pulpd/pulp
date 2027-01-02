package dev.pulpd.pulp.impl.plugin.source.factory;

import dev.pulpd.pulp.impl.plugin.source.PluginSource;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * Creates the {@link PluginSource} for one folder.
 */
@FunctionalInterface
public interface FolderSourceFactory {

    /**
     * Creates a source that supplies the jars in a folder.
     *
     * @param folder the folder to read
     * @param logger where jars that cannot be opened are reported
     * @return the source
     */
    PluginSource create(Path folder, Logger logger);
}
