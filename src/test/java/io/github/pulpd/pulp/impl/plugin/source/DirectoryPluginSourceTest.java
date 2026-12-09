package io.github.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import io.github.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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
        this.source = new DirectoryPluginSource(this.folder, this.logger, this.opener);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fs.close();
    }

    @Test
    void isEmptyWhenTheFolderIsMissing() throws IOException {
        DirectoryPluginSource missing = new DirectoryPluginSource(this.fs.getPath("/nowhere"), this.logger, this.opener);

        assertEquals(List.of(), missing.open());
        verifyNoInteractions(this.opener);
    }

    @Test
    void opensOnlyJarFilesInNameOrder() throws IOException {
        Path b = Files.createFile(this.folder.resolve("b.JAR"));
        Path a = Files.createFile(this.folder.resolve("a.jar"));
        Files.createFile(this.folder.resolve("nodes.txt"));
        Files.createDirectory(this.folder.resolve("folder.jar"));
        when(this.opener.open(a)).thenReturn(this.first);
        when(this.opener.open(b)).thenReturn(this.second);

        assertEquals(List.of(this.first, this.second), this.source.open());
    }

    @Test
    void logsAndSkipsAJarThatCannotBeOpened() throws IOException {
        Path bad = Files.createFile(this.folder.resolve("bad.jar"));
        Path good = Files.createFile(this.folder.resolve("good.jar"));
        IOException failure = new IOException("not a zip");
        when(this.opener.open(bad)).thenThrow(failure);
        when(this.opener.open(good)).thenReturn(this.first);

        assertEquals(List.of(this.first), this.source.open());
        verify(this.logger).error(anyString(), eq(bad.getFileName()), eq(failure));
    }
}
