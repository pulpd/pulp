package io.github.pulpd.pulp.impl.plugin.scan;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import io.github.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import io.github.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.github.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.github.pulpd.pulp.impl.plugin.source.PluginSource;
import org.bukkit.plugin.InvalidDescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidateScannerTest {

    @Mock
    private PluginSource source;

    @Mock
    private DescriptorReader reader;

    @Mock
    private Logger logger;

    @Mock
    private PluginArchive first;

    @Mock
    private PluginArchive second;

    private final Descriptor descriptor = Descriptors.descriptor("Shop");

    private final Descriptor otherDescriptor = Descriptors.descriptor("SHOP");

    private PluginCandidate candidate;

    private PluginCandidate otherCandidate;

    private CandidateScanner scanner;

    @BeforeEach
    void setUp() {
        this.candidate = new PluginCandidate(this.first, this.descriptor);
        this.otherCandidate = new PluginCandidate(this.second, this.otherDescriptor);
        this.scanner = new CandidateScanner(this.source, this.reader, this.logger, NameKeys.lowerCase());
    }

    @Test
    void pairsEachArchiveWithItsDescriptor() throws Exception {
        when(this.source.open()).thenReturn(List.of(this.first));
        when(this.reader.read(this.first)).thenReturn(Optional.of(this.descriptor));

        assertEquals(List.of(this.candidate), this.scanner.scan());
        verify(this.first, never()).close();
    }

    @Test
    void dropsAndClosesAnArchiveWithoutADescriptor() throws Exception {
        when(this.source.open()).thenReturn(List.of(this.first));
        when(this.reader.read(this.first)).thenReturn(Optional.empty());
        when(this.first.location()).thenReturn(Path.of("empty.jar"));

        assertEquals(List.of(), this.scanner.scan());
        verify(this.first).close();
        verify(this.logger).warn(anyString(), eq(Path.of("empty.jar")));
    }

    @Test
    void dropsAndClosesAnArchiveWithABrokenDescriptor() throws Exception {
        InvalidDescriptionException broken = new InvalidDescriptionException("broken");
        when(this.source.open()).thenReturn(List.of(this.first));
        when(this.reader.read(this.first)).thenThrow(broken);
        when(this.first.location()).thenReturn(Path.of("broken.jar"));

        assertEquals(List.of(), this.scanner.scan());
        verify(this.first).close();
        verify(this.logger).error(anyString(), eq(Path.of("broken.jar")), eq(broken));
    }

    @Test
    void keepsTheFirstOfTwoPluginsWhoseNamesDifferOnlyByCase() throws Exception {
        when(this.source.open()).thenReturn(List.of(this.first, this.second));
        when(this.reader.read(this.first)).thenReturn(Optional.of(this.descriptor));
        when(this.reader.read(this.second)).thenReturn(Optional.of(this.otherDescriptor));
        when(this.first.location()).thenReturn(Path.of("a.jar"));
        when(this.second.location()).thenReturn(Path.of("b.jar"));

        assertEquals(List.of(this.candidate), this.scanner.scan());
        verify(this.second).close();
        verify(this.first, never()).close();
    }

    @Test
    void logsAnArchiveThatCannotBeClosed() throws Exception {
        IOException failure = new IOException("stuck");
        when(this.source.open()).thenReturn(List.of(this.first));
        when(this.reader.read(this.first)).thenReturn(Optional.empty());
        when(this.first.location()).thenReturn(Path.of("stuck.jar"));
        doThrow(failure).when(this.first).close();

        assertEquals(List.of(), this.scanner.scan());
        verify(this.logger).warn(anyString(), eq(Path.of("stuck.jar")), eq(failure));
    }
}
