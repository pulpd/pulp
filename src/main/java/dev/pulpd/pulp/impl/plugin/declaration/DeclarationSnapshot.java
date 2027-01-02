package dev.pulpd.pulp.impl.plugin.declaration;

import java.util.Map;

/**
 * The declarations held at one moment.
 *
 * @param byKey each declaration by the plugin's name key
 */
public record DeclarationSnapshot(Map<String, Declaration> byKey) {

    /**
     * Copies the map.
     *
     * @param byKey each declaration by the plugin's name key
     */
    public DeclarationSnapshot {
        byKey = Map.copyOf(byKey);
    }
}
