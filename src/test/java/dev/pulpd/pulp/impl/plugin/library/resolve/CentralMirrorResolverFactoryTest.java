package dev.pulpd.pulp.impl.plugin.library.resolve;

import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class CentralMirrorResolverFactoryTest {

    private CentralMirrorResolverFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new CentralMirrorResolverFactory();
    }

    // MavenLibraryResolver has no getter for its repos so
    @Test
    void createsAResolverWithoutTouchingTheNetwork() {
        MavenLibraryResolver resolver = this.factory.create();

        assertNotNull(resolver);
    }
}
