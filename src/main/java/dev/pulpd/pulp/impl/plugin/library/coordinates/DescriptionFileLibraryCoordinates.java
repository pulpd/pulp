package dev.pulpd.pulp.impl.plugin.library.coordinates;

import java.util.List;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.PluginDescriptionFile;

/**
 * Reads the {@code libraries:} list of a {@code plugin.yml}
 *
 * @apiNote A {@code paper-plugin.yml} has no such list, because its libraries come from a {@code loader:}
 *          class
 */
public final class DescriptionFileLibraryCoordinates implements LibraryCoordinates {

    /**
     * Creates the reader.
     */
    public DescriptionFileLibraryCoordinates() {}

    /**
     * Lists the libraries of a {@code plugin.yml} plugin.
     *
     * @param meta the plugin's metadata
     * @return the plugin's libraries, or an empty list if the metadata is not from a {@code plugin.yml}
     */
    @Override
    public List<String> of(PluginMeta meta) {
        return meta instanceof PluginDescriptionFile description ? description.getLibraries() : List.of();
    }
}
