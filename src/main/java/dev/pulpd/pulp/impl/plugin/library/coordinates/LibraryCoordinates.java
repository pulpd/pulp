package dev.pulpd.pulp.impl.plugin.library.coordinates;

import java.util.List;

import io.papermc.paper.plugin.configuration.PluginMeta;

/**
 * Reads the libraries a plugin asks for.
 */
@FunctionalInterface
public interface LibraryCoordinates {

    /**
     * Lists a plugin's libraries.
     *
     * @param meta the plugin's metadata
     * @return the Maven coordinates of the libraries, such as {@code com.google.code.gson:gson:2.11.0},
     *         or an empty list if the plugin asks for none
     */
    List<String> of(PluginMeta meta);
}
