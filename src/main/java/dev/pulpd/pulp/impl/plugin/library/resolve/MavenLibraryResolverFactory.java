package dev.pulpd.pulp.impl.plugin.library.resolve;

import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;

/**
 * Creates Paper's Maven library resolver.
 */
@FunctionalInterface
public interface MavenLibraryResolverFactory {

    /**
     * Creates a resolver that is ready to be given libraries.
     *
     * @return a new resolver with its repositories set
     */
    MavenLibraryResolver create();
}
