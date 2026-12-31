package dev.pulpd.pulp.impl.plugin.library.resolve;

import java.nio.file.Path;
import java.util.List;

import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;

/**
 * Resolves Maven coordinates to jar files and downloads any that are missing.
 */
public final class MavenLibraryPaths implements LibraryPaths {

    private final MavenLibraryResolverFactory resolvers;
    private final LibraryStoreFactory stores;

    /**
     * Creates a resolver that uses the Central mirror and collects jar files in a
     * {@link CollectingLibraryStore}.
     */
    public MavenLibraryPaths() {
        this(new CentralMirrorResolverFactory(), CollectingLibraryStore::new);
    }

    /**
     * Creates a resolver from its dependencies.
     *
     * @param resolvers creates the Maven resolver for one resolution
     * @param stores creates the store that collects the jar files
     */
    MavenLibraryPaths(MavenLibraryResolverFactory resolvers, LibraryStoreFactory stores) {
        this.resolvers = resolvers;
        this.stores = stores;
    }

    /**
     * Finds the jar of every library and of every library they need, downloading what is missing.
     *
     * @param coordinates the Maven coordinates of the libraries
     * @return the jar files, which stay where they are
     * @throws LibraryLoadingException if a coordinate is invalid or a library cannot be downloaded
     */
    @Override
    public List<Path> resolve(List<String> coordinates) {
        MavenLibraryResolver resolver = this.resolvers.create();
        for (String coordinate : coordinates) resolver.addDependency(dependency(coordinate));
        CollectingLibraryStore store = this.stores.create();
        resolver.register(store);
        return store.paths();
    }

    private static Dependency dependency(String coordinate) {
        try {
            return new Dependency(new DefaultArtifact(coordinate), null);
        } catch (IllegalArgumentException e) {
            throw new LibraryLoadingException("Invalid library " + coordinate, e);
        }
    }
}
