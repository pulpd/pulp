package dev.pulpd.pulp.impl.plugin.library.resolve;

import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.repository.RemoteRepository;

/**
 * Creates a resolver that downloads from Paper's default Maven Central mirror.
 *
 * @apiNote The mirror can be changed with the {@code PAPER_DEFAULT_CENTRAL_REPOSITORY} environment
 *          variable or the {@code org.bukkit.plugin.java.LibraryLoader.centralURL} system property.
 *          Paper's resolver keeps its donwloads in the {@code libraries} folder of the working
 *          directory.
 */
public class CentralMirrorResolverFactory implements MavenLibraryResolverFactory {

    /**
     * Creates the factory.
     */
    public CentralMirrorResolverFactory() {}

    /**
     * Creates a resolver with the Central mirror as its only repository.
     *
     * @return a new resolver
     */
    @Override
    public MavenLibraryResolver create() {
        MavenLibraryResolver resolver = new MavenLibraryResolver();
        resolver.addRepository(new RemoteRepository.Builder("central", "default",
                MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
        return resolver;
    }
}
