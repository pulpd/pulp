package dev.pulpd.pulp.impl.plugin.late.read;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArchiveCandidateReaderTest {

    @Mock
    private ArchiveOpener opener;

    @Mock
    private DescriptorReader descriptors;

    @Mock
    private PluginArchive archive;

    private final Path jar = Path.of("demo.jar");

    private ArchiveCandidateReader reader;

    @BeforeEach
    void setUp() {
        this.reader = new ArchiveCandidateReader(this.opener, this.descriptors);
    }

    @Test
    void readsTheDescriptorOfTheOpenedJar() throws Exception {
        Descriptor descriptor = Descriptors.descriptor();
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenReturn(Optional.of(descriptor));

        PluginCandidate candidate = this.reader.read(this.jar);

        assertEquals(new PluginCandidate(this.archive, descriptor), candidate);
    }

    @Test
    void rejectsAJarThatCannotBeOpened() throws Exception {
        IOException failure = new IOException("not a zip");
        when(this.opener.open(this.jar)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class, () -> this.reader.read(this.jar));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void closesAJarWithoutADescriptor() throws Exception {
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenReturn(Optional.empty());

        assertThrows(InvalidPluginException.class, () -> this.reader.read(this.jar));

        verify(this.archive).close();
    }

    @Test
    void passesOnAnInvalidDescriptor() throws Exception {
        InvalidDescriptionException failure = new InvalidDescriptionException("bad");
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenThrow(failure);

        InvalidDescriptionException thrown = assertThrows(InvalidDescriptionException.class,
                () -> this.reader.read(this.jar));

        assertSame(failure, thrown);
    }

    @Test
    void wrapsADescriptorThatCannotBeRead() throws Exception {
        IOException failure = new IOException("disk");
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class, () -> this.reader.read(this.jar));

        assertSame(failure, thrown.getCause());
    }


    @Test
    void closesAJarWhoseDescriptorCannotBeRead() throws Exception {
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenThrow(new IOException("disk"));

        assertThrows(InvalidPluginException.class, () -> this.reader.read(this.jar));

        verify(this.archive).close();
    }

    @Test
    void keepsTheFailureWhenTheJarCannotBeClosedEither() throws Exception {
        InvalidDescriptionException failure = new InvalidDescriptionException("bad");
        IOException closing = new IOException("busy");
        when(this.opener.open(this.jar)).thenReturn(this.archive);
        when(this.descriptors.read(this.archive)).thenThrow(failure);
        doThrow(closing).when(this.archive).close();

        InvalidDescriptionException thrown = assertThrows(InvalidDescriptionException.class,
                () -> this.reader.read(this.jar));

        assertArrayEquals(new Throwable[]{closing}, thrown.getSuppressed());
    }
}
