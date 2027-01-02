package dev.pulpd.pulp.impl.plugin.source;

import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import dev.pulpd.pulp.impl.plugin.source.check.JarCheck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListPluginSourceTest {

    @Mock
    private Logger logger;

    @Mock
    private ArchiveOpener opener;

    @Mock
    private JarCheck jars;

    @Mock
    private PluginArchive first;

    @Mock
    private PluginArchive second;

    private final List<Path> files = new ArrayList<>();
    private ListPluginSource source;

    @BeforeEach
    void setUp() {
        this.source = new ListPluginSource(this.files, this.logger, this.opener, this.jars);
    }

    private Path file(String name, boolean jar) {
        Path file = Path.of(name);
        this.files.add(file);
        when(this.jars.isJar(file)).thenReturn(jar);
        return file;
    }

    @Test
    void opensTheJarsInTheOrderGiven() throws IOException {
        Path b = file("b.jar", true);
        Path a = file("a.jar", true);
        when(this.opener.open(b)).thenReturn(this.first);
        when(this.opener.open(a)).thenReturn(this.second);

        List<PluginArchive> archives = this.source.open();

        assertEquals(List.of(this.first, this.second), archives);
    }

    @Test
    void ignoresFilesThatAreNotJars() throws Exception {
        file("nodes.txt", false);

        List<PluginArchive> archives = this.source.open();

        assertEquals(List.of(), archives);
    }

    @Test
    void logsAJarThatCannotBeOpened() throws IOException {
        Path bad = file("bad.jar", true);
        IOException failure = new IOException();
        when(this.opener.open(bad)).thenThrow(failure);

        this.source.open();

        verify(this.logger).error(anyString(), eq(bad.getFileName()), eq(failure));
    }
}
