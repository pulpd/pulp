package io.github.pulpd.pulp.impl.plugin.scan;

import java.util.Objects;

import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Pairs a plugin archive with the descriptor read from it.
 *
 * @param archive the open archive the plugin's classes and resources came from
 * @param descriptor what the archive's descriptor file declares
 */
public record PluginCandidate(PluginArchive archive, Descriptor descriptor) {

    /**
     * Checks that both components are present.
     *
     * @param archive the open archive
     * @param descriptor the archive's descriptor
     */
    public PluginCandidate {
        Objects.requireNonNull(archive, "archive");
        Objects.requireNonNull(descriptor, "descriptor");
    }

    /**
     * Returns the plugin's name.
     *
     * @return the name from the plugin's descriptor
     */
    public String name() {
        return descriptor().name();
    }
}
