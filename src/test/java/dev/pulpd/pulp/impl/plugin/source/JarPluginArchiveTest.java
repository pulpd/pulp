package dev.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.jar.Manifest;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dev.pulpd.pulp.impl.plugin.source.fixture.TestJars;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JarPluginArchiveTest {

    private static final byte[] PLUGIN_YML = "name: Shop\n".getBytes(StandardCharsets.UTF_8);

    private final FileSystem memory = Jimfs.newFileSystem(Configuration.unix());

    private Path jar;

    private JarPluginArchive archive;

    @BeforeEach
    void setUp() throws IOException {
        this.jar = TestJars.jar(this.memory.getPath("/Shop.jar"), Map.of("plugin.yml", PLUGIN_YML,
                "META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Title: Shop\n".getBytes(StandardCharsets.UTF_8)));
        this.archive = JarPluginArchive.open(this.jar);
    }

    @AfterEach
    void closeFileSystem() throws IOException {
        this.archive.close();
        this.memory.close();
    }

    @Test
    void isLocatedAtTheJar() {
        Path location = this.archive.location();

        assertEquals(this.jar, location);
    }

    @Test
    void containsAnEntryInTheJar() throws Exception {
        boolean contained = this.archive.contains("plugin.yml");

        assertTrue(contained);
    }

    @Test
    void doesNotContainAMissingEntry() throws Exception {
        boolean contained = this.archive.contains("missing.yml");

        assertFalse(contained);
    }

    @Test
    void readsAJarFromAnotherFileSystem() throws Exception {
        try (InputStream in = this.archive.open("plugin.yml")) {
            assertArrayEquals(PLUGIN_YML, in.readAllBytes());
        }
    }

    @Test
    void opensNothingForAMissingEntry() throws Exception {
        InputStream in = this.archive.open("missing.yml");

        assertNull(in);
    }

    @Test
    void readsTheManifest() throws Exception {
        Manifest manifest = this.archive.manifest();

        assertEquals("Shop", manifest.getMainAttributes().getValue("Implementation-Title"));
    }

    @Test
    void hasNoManifestWhenTheJarHasNone() throws Exception {
        Path bare = TestJars.jar(this.memory.getPath("/Bare.jar"), Map.of("plugin.yml", PLUGIN_YML));
        try (JarPluginArchive archive = JarPluginArchive.open(bare)) {
            Manifest manifest = archive.manifest();

            assertNull(manifest);
        }
    }

    @Test
    void refusesToReadOnceClosed() throws Exception {
        this.archive.close();

        assertThrows(IOException.class, () -> this.archive.open("plugin.yml"));
    }

    @Test
    void reportsAFileThatIsNotAZipAsUnreadable() throws Exception {
        Path text = Files.writeString(this.memory.getPath("/broken.JAR"), "not a zip");

        assertThrows(IOException.class, () -> JarPluginArchive.open(text));
    }
}
