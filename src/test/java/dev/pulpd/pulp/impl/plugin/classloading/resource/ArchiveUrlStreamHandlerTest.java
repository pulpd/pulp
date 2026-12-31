package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.net.URI;
import java.net.URL;
import java.net.URLConnection;

import dev.pulpd.pulp.impl.plugin.classloading.resource.fixture.FixtureUrlConnection;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchiveUrlStreamHandlerTest {

    @Mock
    private PluginArchive archive;

    @Mock
    private ArchiveConnectionFactory connections;

    private ArchiveUrlStreamHandler handler;

    @BeforeEach
    void setUp() {
        this.handler = new ArchiveUrlStreamHandler(this.archive, this.connections);
    }

    @Test
    void opensTheConnectionTheFactoryCreatesForTheUrlAndArchive() throws Exception {
        URL url = URI.create("file:///x").toURL();
        URLConnection connection = new FixtureUrlConnection(url);
        when(this.connections.create(url, this.archive)).thenReturn(connection);

        URLConnection opened = this.handler.openConnection(url);

        assertSame(connection, opened);
    }
}
