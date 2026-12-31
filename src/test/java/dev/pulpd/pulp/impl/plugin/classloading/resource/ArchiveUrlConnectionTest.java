package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.classloading.resource.fixture.FixtureUrlStreamHandler;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchiveUrlConnectionTest {

    @Mock
    private PluginArchive archive;

    private ArchiveUrlConnection connection(String path) throws Exception {
        return new ArchiveUrlConnection(URL.of(new URI("pulp-archive", null, path, null),
                new FixtureUrlStreamHandler()), this.archive);
    }

    @Test
    void keepsQuestionMarksAndHashesInTheFileName() throws Exception {
        when(this.archive.open("a?b#c%d.yml")).thenReturn(new ByteArrayInputStream(new byte[]{4}));
        ArchiveUrlConnection connection = connection("/a?b#c%d.yml");

        try (InputStream in = connection.getInputStream()) {

            assertArrayEquals(new byte[]{4}, in.readAllBytes());
        }
    }

    @Test
    void streamsTheFileNamedByTheUrlPathWithoutItsLeadingSlash() throws Exception {
        when(this.archive.open("config.yml")).thenReturn(new ByteArrayInputStream(new byte[]{1, 2}));
        ArchiveUrlConnection connection = connection("/config.yml");

        try (InputStream in = connection.getInputStream()) {

            assertArrayEquals(new byte[]{1, 2}, in.readAllBytes());
        }
    }

    @Test
    void keepsSpacesInTheFileName() throws Exception {
        when(this.archive.open("my file.yml")).thenReturn(new ByteArrayInputStream(new byte[]{3}));
        ArchiveUrlConnection connection = connection("/my file.yml");

        try (InputStream in = connection.getInputStream()) {

            assertArrayEquals(new byte[]{3}, in.readAllBytes());
        }
    }

    @Test
    void failsForAFileTheArchiveLacks() throws Exception {
        when(this.archive.open("gone.yml")).thenReturn(null);

        ArchiveUrlConnection connection = connection("/gone.yml");

        assertThrows(FileNotFoundException.class, connection::getInputStream);
    }
}
