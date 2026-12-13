package dev.pulpd.pulp.impl.plugin.classloading.packaging;

import java.io.IOException;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Reads the package details of a plugin archive.
 */
@FunctionalInterface
public interface PackageAttributesReader {

    /**
     * Reads the details every package of the archive gets.
     *
     * @param archive the plugin's archive
     * @return the details; every component is {@code null} if the archive has no manifest
     * @throws IOException if the manifest exists but cannot be read
     */
    PackageAttributes read(PluginArchive archive) throws IOException;
}
