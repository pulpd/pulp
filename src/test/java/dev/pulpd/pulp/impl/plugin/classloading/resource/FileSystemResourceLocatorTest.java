package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URI;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileSystemResourceLocatorTest {

    @Mock
    private PluginArchive archive;

    @Mock
    private ArchiveDiskCheck disk;

    @Mock
    private ResourceLocator onDisk;

    @Mock
    private ResourceLocator elsewhere;

    private FileSystemResourceLocator locator;

    @BeforeEach
    void setUp() {
        this.locator = new FileSystemResourceLocator(this.disk, this.onDisk, this.elsewhere);
    }

    @Test
    void usesTheDiskLocatorForAnArchiveOnTheDefaultFileSystem() throws Exception {
        URL url = URI.create("file:///a.yml").toURL();
        when(this.disk.isOnDefaultFileSystem(this.archive)).thenReturn(true);
        when(this.onDisk.locate(this.archive, "a.yml")).thenReturn(url);

        URL located = this.locator.locate(this.archive, "a.yml");

        assertSame(url, located);
        verifyNoInteractions(this.elsewhere);
    }

    @Test
    void usesTheOtherLocatorForAnArchiveOnAnotherFileSystem() throws Exception {
        URL url = URI.create("file:///a.yml").toURL();
        when(this.disk.isOnDefaultFileSystem(this.archive)).thenReturn(false);
        when(this.elsewhere.locate(this.archive, "a.yml")).thenReturn(url);

        URL located = this.locator.locate(this.archive, "a.yml");

        assertSame(url, located);
        verifyNoInteractions(this.onDisk);
    }
}
