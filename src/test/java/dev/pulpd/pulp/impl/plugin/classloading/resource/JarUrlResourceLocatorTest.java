package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URI;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JarUrlResourceLocatorTest {

    @Mock
    private PluginArchive archive;

    private JarUrlResourceLocator locator;

    @BeforeEach
    void setUp() {
        this.locator = new JarUrlResourceLocator();
    }

    @Test
    void buildsAJarUrlForAFileTheArchiveHolds() throws Exception {
        when(this.archive.contains("config.yml")).thenReturn(true);
        when(this.archive.locationUri()).thenReturn(URI.create("file:///srv/plugins/shop.jar"));

        URL url = this.locator.locate(this.archive, "config.yml");

        assertEquals("jar:file:///srv/plugins/shop.jar!/config.yml", url.toString());
        assertEquals("jar", url.getProtocol());
    }

    @Test
    void encodesCharactersThatAreNotLegalInAUrlPath() throws Exception {
        when(this.archive.contains("my file#1.yml")).thenReturn(true);
        when(this.archive.locationUri()).thenReturn(URI.create("file:///srv/plugins/shop.jar"));

        URL url = this.locator.locate(this.archive, "my file#1.yml");

        assertEquals("jar:file:///srv/plugins/shop.jar!/my%20file%231.yml", url.toString());
    }

    @Test
    void answersNullForAFileTheArchiveLacks() throws Exception {
        when(this.archive.contains("config.yml")).thenReturn(false);

        URL url = this.locator.locate(this.archive, "config.yml");

        assertNull(url);
    }

    @Test
    void encodesPercentSignsBackslashesAndNonAsciiCharacters() throws Exception {
        when(this.archive.contains("100%\\\u00fc.yml")).thenReturn(true);
        when(this.archive.locationUri()).thenReturn(URI.create("file:///srv/plugins/shop.jar"));

        URL url = this.locator.locate(this.archive, "100%\\\u00fc.yml");

        assertEquals("jar:file:///srv/plugins/shop.jar!/100%25%5C%C3%BC.yml", url.toString());
    }

    @Test
    void answersNullForANameThatStartsWithASlash() throws Exception {
        URL url = this.locator.locate(this.archive, "/config.yml");

        assertNull(url);
    }
}
