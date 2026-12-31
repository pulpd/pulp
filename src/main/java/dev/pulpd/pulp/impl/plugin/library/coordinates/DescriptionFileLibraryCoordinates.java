package dev.pulpd.pulp.impl.plugin.library.coordinates;

import java.util.List;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.PluginDescriptionFile;

/**
 * Reads the {@code libraries:} list from a plugin's description file.
 */
public final class DescriptionFileLibraryCoordinates implements LibraryCoordinates {

    /**
     * Creates the reader.
     */
    public DescriptionFileLibraryCoordinates() {}

    /**
     * Lists the libraries of a plugin that has a description file.
     *
     * @param meta the plugin's metadata
     * @return the plugin's libraries, or an empty list if the metadata is not a
     * {@link PluginDescriptionFile}
     */
    @Override
    public List<String> of(PluginMeta meta) {
        return meta instanceof PluginDescriptionFile description ? description.getLibraries() : List.of();
    }
}
