package dev.pulpd.pulp.impl.plugin.classloading.domain;

import java.security.ProtectionDomain;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Creates the protection domain the classes of one plugin are defined in.
 */
@FunctionalInterface
public interface ProtectionDomainFactory {

    /**
     * Creates the domain for a plugin's archive.
     *
     * @param archive the plugin's archive
     * @return the domain that gives the plugin's classes their code source
     */
    ProtectionDomain create(PluginArchive archive);
}
