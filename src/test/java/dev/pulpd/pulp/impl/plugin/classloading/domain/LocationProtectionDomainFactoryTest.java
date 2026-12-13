package dev.pulpd.pulp.impl.plugin.classloading.domain;

import java.net.URI;
import java.security.ProtectionDomain;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationProtectionDomainFactoryTest {

    @Mock
    private PluginArchive archive;

    private final LocationProtectionDomainFactory factory = new LocationProtectionDomainFactory();

    @Test
    void pointsTheCodeSourceAtTheJar() {
        when(this.archive.locationUri()).thenReturn(URI.create("file:///srv/plugins/shop.jar"));

        ProtectionDomain domain = this.factory.create(this.archive);

        assertEquals("file:/srv/plugins/shop.jar", domain.getCodeSource().getLocation().toString());
    }

    @Test
    void givesNoLocationToAJarOnAFileSystemWithoutAUrlHandler() {
        when(this.archive.locationUri()).thenReturn(URI.create("memory://host/shop.jar"));

        assertNull(this.factory.create(this.archive).getCodeSource().getLocation());
    }
}
