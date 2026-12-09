package io.github.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.util.Map;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import io.github.pulpd.pulp.impl.plugin.source.fixture.TestJars;
import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void closeFileSystem() throws IOException {
        this.memory.close();
    }

    @Test
    void readsAJarFromAnotherFileSystem() throws Exception {
        Path jar = TestJars.jar(this.memory.getPath("/Shop.jar"), Map.of("plugin.yml", PLUGIN_YML,
                "META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Title: Shop\n".getBytes(StandardCharsets.UTF_8)));

        try (JarPluginArchive archive = JarPluginArchive.open(jar)) {
            assertEquals(jar, archive.location());
            assertTrue(archive.contains("plugin.yml"));
            assertFalse(archive.contains("missing.yml"));
            try (InputStream in = archive.open("plugin.yml")) {
                assertArrayEquals(PLUGIN_YML, in.readAllBytes());
            }
            assertNull(archive.open("missing.yml"));
            assertEquals("Shop", archive.manifest().getMainAttributes().getValue("Implementation-Title"));
        }
    }

    @Test
    void hasNoManifestWhenTheJarHasNone() throws Exception {
        Path jar = TestJars.jar(this.memory.getPath("/Shop.jar"), Map.of("plugin.yml", PLUGIN_YML));

        try (JarPluginArchive archive = JarPluginArchive.open(jar)) {
            assertNull(archive.manifest());
        }
    }

    @Test
    void refusesToReadOnceClosed() throws Exception {
        Path jar = TestJars.jar(this.memory.getPath("/Shop.jar"), Map.of("plugin.yml", PLUGIN_YML));
        JarPluginArchive archive = JarPluginArchive.open(jar);
        archive.close();

        assertThrows(IOException.class, () -> archive.open("plugin.yml"));
    }
}
