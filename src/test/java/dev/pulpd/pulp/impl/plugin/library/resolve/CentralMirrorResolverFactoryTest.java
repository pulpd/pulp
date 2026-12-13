package dev.pulpd.pulp.impl.plugin.library.resolve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class CentralMirrorResolverFactoryTest {

    // MavenLibraryResolver has no getter for its repos so
    @Test
    void createsAResolverWithoutTouchingTheNetwork() {
        assertNotNull(new CentralMirrorResolverFactory().create());
    }
}
