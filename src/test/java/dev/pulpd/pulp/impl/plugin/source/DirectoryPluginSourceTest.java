package dev.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import dev.pulpd.pulp.impl.plugin.source.check.JarCheck;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DirectoryPluginSourceTest {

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

    private FileSystem fs;
    private Path folder;
    private DirectoryPluginSource source;

    @BeforeEach
    void setUp() throws IOException {
        this.fs = Jimfs.newFileSystem(Configuration.unix());
        this.folder = Files.createDirectory(this.fs.getPath("/plugins"));
        this.source = new DirectoryPluginSource(this.folder, this.logger, this.opener, this.jars);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fs.close();
    }

    @Test
    void isEmptyWhenTheFolderIsMissing() throws IOException {
        DirectoryPluginSource missing = new DirectoryPluginSource(this.fs.getPath("/nowhere"), this.logger, this.opener,
                this.jars);

        List<PluginArchive> archives = missing.open();

        assertEquals(List.of(), archives);
        verifyNoInteractions(this.opener);
    }

    @Test
    void opensOnlyTheJarsInNameOrder() throws IOException {
        Path b = Files.createFile(this.folder.resolve("b.jar"));
        Path a = Files.createFile(this.folder.resolve("a.jar"));
        Path text = Files.createFile(this.folder.resolve("nodes.txt"));
        when(this.jars.isJar(a)).thenReturn(true);
        when(this.jars.isJar(b)).thenReturn(true);
        when(this.jars.isJar(text)).thenReturn(false);
        when(this.opener.open(a)).thenReturn(this.first);
        when(this.opener.open(b)).thenReturn(this.second);

        List<PluginArchive> archives = this.source.open();

        assertEquals(List.of(this.first, this.second), archives);
    }

    @Test
    void logsAJarThatCannotBeOpened() throws IOException {
        Path bad = Files.createFile(this.folder.resolve("bad.jar"));
        IOException failure = new IOException("not a zip");
        when(this.jars.isJar(bad)).thenReturn(true);
        when(this.opener.open(bad)).thenThrow(failure);

        this.source.open();

        verify(this.logger).error(anyString(), eq(bad.getFileName()), eq(failure));
    }

    @Test
    void skipsAJarThatCannotBeOpened() throws IOException {
        Path bad = Files.createFile(this.folder.resolve("bad.jar"));
        Path good = Files.createFile(this.folder.resolve("good.jar"));
        when(this.jars.isJar(bad)).thenReturn(true);
        when(this.jars.isJar(good)).thenReturn(true);
        when(this.opener.open(bad)).thenThrow(new IOException("not a zip"));
        when(this.opener.open(good)).thenReturn(this.first);

        List<PluginArchive> archives = this.source.open();

        assertEquals(List.of(this.first), archives);
    }
}
