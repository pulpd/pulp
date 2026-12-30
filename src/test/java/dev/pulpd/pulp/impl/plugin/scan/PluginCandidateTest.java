package dev.pulpd.pulp.impl.plugin.scan;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PluginCandidateTest {

    @Mock
    private PluginArchive archive;

    private Descriptor descriptor;

    @BeforeEach
    void setUp() {
        this.descriptor = Descriptors.descriptor();
    }

    @Test
    void takesItsNameFromTheDescriptor() {
        when(this.descriptor.meta().getName()).thenReturn("Shop");
        PluginCandidate candidate = new PluginCandidate(this.archive, this.descriptor);

        String name = candidate.name();

        assertEquals("Shop", name);
    }

    @Test
    void rejectsAMissingArchive() {
        assertThrows(NullPointerException.class, () -> new PluginCandidate(null, this.descriptor));
    }

    @Test
    void rejectsAMissingDescriptor() {
        assertThrows(NullPointerException.class, () -> new PluginCandidate(this.archive, null));
    }
}
