package io.github.pulpd.pulp.impl.plugin.source;

import java.io.ByteArrayInputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class PluginArchiveTest {

    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private PluginArchive archive;

    @Test
    void readsAWholeEntry() throws Exception {
        doReturn(new ByteArrayInputStream(new byte[] {1, 2})).when(this.archive).open("plugin.yml");

        assertArrayEquals(new byte[] {1, 2}, this.archive.read("plugin.yml"));
    }

    @Test
    void readsNothingForAMissingEntry() throws Exception {
        doReturn(null).when(this.archive).open("missing.yml");

        assertNull(this.archive.read("missing.yml"));
    }
}
