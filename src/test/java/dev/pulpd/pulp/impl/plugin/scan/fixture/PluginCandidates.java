package dev.pulpd.pulp.impl.plugin.scan.fixture;


import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

import static dev.pulpd.pulp.fixture.Mocks.lenient;

/**
 * Builds plugin candidates
 */
public final class PluginCandidates {

    private PluginCandidates() {}

    /**
     * Creates a candidate with a name and dependencies.
     *
     * @param name the plugin's name
     * @param dependencies its dependencies
     * @return the mocked candidate
     */
    public static PluginCandidate candidate(String name, Dependency... dependencies) {
        return new PluginCandidate(lenient(PluginArchive.class), Descriptors.descriptor(name, dependencies));
    }
}
