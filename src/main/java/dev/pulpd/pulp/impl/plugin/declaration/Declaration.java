package dev.pulpd.pulp.impl.plugin.declaration;

import java.util.List;

/**
 * What one plugin declares about other plugins.
 *
 * @param key the plugin's name key
 * @param joined the name keys of the dependencies whose classpath the plugin joins, required or not
 */
public record Declaration(String key, List<String> joined) {

    /**
     * Copies the list.
     *
     * @param key the plugin's name key
     * @param joined the name keys of the dependencies whose classpath the plugin joins
     */
    public Declaration {
        joined = List.copyOf(joined);
    }
}
