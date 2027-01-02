package dev.pulpd.pulp.impl.plugin.late.read;

import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;

import java.nio.file.Path;

/**
 * Reads one jar as a plugin that could be loaded.
 */
@FunctionalInterface
public interface CandidateReader {

    /**
     * Opens a jar and reads its descriptor. The caller owns the returned archive and must close it.
     *
     * @param jar the jar to read
     * @return the plugin found in the jar
     * @throws InvalidPluginException if the jar cannot be read or has no plugin descriptor
     * @throws InvalidDescriptionException if the descriptor is not valid
     */
    PluginCandidate read(Path jar) throws InvalidPluginException, InvalidDescriptionException;
}
