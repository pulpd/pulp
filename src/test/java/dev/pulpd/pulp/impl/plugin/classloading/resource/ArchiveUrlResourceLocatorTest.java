package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URL;
import java.net.URLStreamHandler;

import dev.pulpd.pulp.impl.plugin.classloading.resource.fixture.FixtureUrlStreamHandler;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchiveUrlResourceLocatorTest {

    @Mock
    private PluginArchive archive;

    @Mock
    private ArchiveHandlerFactory handlers;

    private final URLStreamHandler handler = new FixtureUrlStreamHandler();

    private ArchiveUrlResourceLocator locator;

    @BeforeEach
    void setUp() {
        this.locator = new ArchiveUrlResourceLocator(this.handlers);
    }

    @Test
    void buildsAnArchiveUrlWithTheNamePercentEncoded() throws Exception {
        when(this.archive.contains("my file.yml")).thenReturn(true);
        when(this.handlers.create(this.archive)).thenReturn(this.handler);

        URL url = this.locator.locate(this.archive, "my file.yml");

        assertEquals("pulp-archive", url.getProtocol());
        assertEquals("/my%20file.yml", url.getPath());
    }

    @Test
    void encodesCharactersThatAreSpecialInUrls() throws Exception {
        when(this.archive.contains("a?b#c.yml")).thenReturn(true);
        when(this.handlers.create(this.archive)).thenReturn(this.handler);

        URL url = this.locator.locate(this.archive, "a?b#c.yml");

        assertEquals("/a%3Fb%23c.yml", url.getPath());
        assertNull(url.getQuery());
    }

    @Test
    void answersNullForAFileTheArchiveLacks() throws Exception {
        when(this.archive.contains("config.yml")).thenReturn(false);

        URL url = this.locator.locate(this.archive, "config.yml");

        assertNull(url);
        verifyNoInteractions(this.handlers);
    }
}
