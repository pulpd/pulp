package dev.pulpd.pulp.impl.plugin.scan;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PluginCandidateTest {

    @Mock
    private PluginArchive archive;

    private final Descriptor descriptor = Descriptors.descriptor("Shop");

    @Test
    void takesItsNameFromTheDescriptor() {
        assertEquals("Shop", new PluginCandidate(this.archive, this.descriptor).name());
    }

    @Test
    void rejectsAMissingArchiveOrDescriptor() {
        assertThrows(NullPointerException.class, () -> new PluginCandidate(null, this.descriptor));
        assertThrows(NullPointerException.class, () -> new PluginCandidate(this.archive, null));
    }
}
