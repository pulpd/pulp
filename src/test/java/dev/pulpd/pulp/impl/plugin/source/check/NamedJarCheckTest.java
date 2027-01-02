package dev.pulpd.pulp.impl.plugin.source.check;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NamedJarCheckTest {

    private FileSystem fs;
    private NamedJarCheck check;

    @BeforeEach
    void setUp() {
        this.fs = Jimfs.newFileSystem(Configuration.unix());
        this.check = new NamedJarCheck();
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fs.close();
    }

    @Test
    void takesAFileEndingInJarInAnyCase() throws IOException {
        Path file = Files.createFile(this.fs.getPath("/a.JAR"));

        boolean jar = this.check.isJar(file);

        assertTrue(jar);
    }

    @Test
    void refusesAnotherKindOfFile() throws IOException {
        Path file = Files.createFile(this.fs.getPath("/a.txt"));

        boolean jar = this.check.isJar(file);

        assertFalse(jar);
    }

    @Test
    void refusesAFolderNamedLikeAJar() throws IOException {
        Path folder = Files.createDirectory(this.fs.getPath("/folder.jar"));

        boolean jar = this.check.isJar(folder);

        assertFalse(jar);
    }
}
