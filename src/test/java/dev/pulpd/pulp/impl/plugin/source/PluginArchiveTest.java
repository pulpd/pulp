package dev.pulpd.pulp.impl.plugin.source;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class PluginArchiveTest {

    // calls real methods, use doReturn for safety!!
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private PluginArchive archive;

    @Test
    void readsAWholeEntry() throws Exception {
        doReturn(new ByteArrayInputStream(new byte[] {1, 2})).when(this.archive).open("plugin.yml");

        byte[] content = this.archive.read("plugin.yml");

        assertArrayEquals(new byte[] {1, 2}, content);
    }

    @Test
    void readsNothingForAMissingEntry() throws Exception {
        doReturn(null).when(this.archive).open("missing.yml");

        byte[] content = this.archive.read("missing.yml");

        assertNull(content);
    }

    @Test
    void describesItsLocationAsAUri() {
        Path jar = Path.of("shop.jar");
        doReturn(jar).when(this.archive).location();

        URI uri = this.archive.locationUri();

        assertEquals(jar.toUri(), uri);
    }
}
