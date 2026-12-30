package dev.pulpd.pulp.impl.plugin.descriptor;

import java.util.List;
import java.util.Optional;

import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DescriptorReaderTest {

    private static final byte[] CONTENT = {1, 2, 3};

    @Mock
    private DescriptorFormat paper;

    @Mock
    private DescriptorFormat legacy;

    @Mock
    private PluginArchive archive;

    private Descriptor descriptor;

    private DescriptorReader reader;

    @BeforeEach
    void setUp() {
        this.descriptor = Descriptors.descriptor();
        this.reader = new DescriptorReader(List.of(this.paper, this.legacy));
    }

    @Test
    void usesTheFirstFormatWhoseFileExists() throws Exception {
        when(this.paper.entryName()).thenReturn("paper-plugin.yml");
        when(this.archive.read("paper-plugin.yml")).thenReturn(CONTENT);
        when(this.paper.parse(CONTENT)).thenReturn(this.descriptor);

        Optional<Descriptor> read = this.reader.read(this.archive);

        assertEquals(Optional.of(this.descriptor), read);
        verifyNoInteractions(this.legacy);
    }

    @Test
    void fallsBackToTheNextFormat() throws Exception {
        when(this.paper.entryName()).thenReturn("paper-plugin.yml");
        when(this.legacy.entryName()).thenReturn("plugin.yml");
        when(this.archive.read("paper-plugin.yml")).thenReturn(null);
        when(this.archive.read("plugin.yml")).thenReturn(CONTENT);
        when(this.legacy.parse(CONTENT)).thenReturn(this.descriptor);

        Optional<Descriptor> read = this.reader.read(this.archive);

        assertEquals(Optional.of(this.descriptor), read);
    }

    @Test
    void isEmptyWhenNoFormatsFileExists() throws Exception {
        when(this.paper.entryName()).thenReturn("paper-plugin.yml");
        when(this.legacy.entryName()).thenReturn("plugin.yml");
        when(this.archive.read("paper-plugin.yml")).thenReturn(null);
        when(this.archive.read("plugin.yml")).thenReturn(null);

        Optional<Descriptor> read = this.reader.read(this.archive);

        assertEquals(Optional.empty(), read);
    }
}
