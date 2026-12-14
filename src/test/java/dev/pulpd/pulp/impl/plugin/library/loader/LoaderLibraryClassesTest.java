package dev.pulpd.pulp.impl.plugin.library.loader;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

import dev.pulpd.pulp.impl.plugin.source.fixture.TestJars;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoaderLibraryClassesTest {

    @TempDir
    private Path folder;

    private URLClassLoader loaderOver(Path jar) throws Exception {
        return new URLClassLoader(new URL[] {jar.toUri().toURL()}, LoaderLibraryClassesTest.class.getClassLoader());
    }

    @Test
    void findsAClassTheClassLoaderCanLoad() throws Exception {
        Path jar = TestJars.jar(this.folder.resolve("lib.jar"), Map.of());

        try (URLClassLoader loader = loaderOver(jar)) {
            assertEquals(String.class, new LoaderLibraryClasses(loader).find("java.lang.String").orElseThrow());
        }
    }

    @Test
    void findsNothingForAClassNoLibraryHas() throws Exception {
        Path jar = TestJars.jar(this.folder.resolve("lib.jar"), Map.of());

        try (URLClassLoader loader = loaderOver(jar)) {
            assertTrue(new LoaderLibraryClasses(loader).find("com.example.Missing").isEmpty());
        }
    }

    @Test
    void closesTheClassLoaderSoItsJarIsReleased() throws Exception {
        Path jar = TestJars.jar(this.folder.resolve("lib.jar"),
                Map.of("data.txt", "x".getBytes(StandardCharsets.UTF_8)));
        URLClassLoader loader = loaderOver(jar);
        assertNotNull(loader.findResource("data.txt"));

        new LoaderLibraryClasses(loader).close();

        assertNull(loader.findResource("data.txt"));
    }
}
