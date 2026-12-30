package dev.pulpd.pulp.impl.plugin.library.loader;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.pulpd.pulp.impl.plugin.source.fixture.TestJars;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoaderLibraryClassesTest {

    @TempDir
    private Path folder;

    private URLClassLoader loader;

    private LoaderLibraryClasses libraries;

    @BeforeEach
    void setUp() throws Exception {
        Path jar = TestJars.jar(this.folder.resolve("lib.jar"),
                Map.of("data.txt", "x".getBytes(StandardCharsets.UTF_8)));
        this.loader = new URLClassLoader(new URL[] {jar.toUri().toURL()},
                LoaderLibraryClassesTest.class.getClassLoader());
        this.libraries = new LoaderLibraryClasses(this.loader);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.loader.close();
    }

    @Test
    void findsAClassTheClassLoaderCanLoad() {
        Optional<Class<?>> found = this.libraries.find("java.lang.String");

        assertEquals(String.class, found.orElseThrow());
    }

    @Test
    void findsNothingForAClassNoLibraryHas() {
        Optional<Class<?>> found = this.libraries.find("com.example.Missing");

        assertTrue(found.isEmpty());
    }

    @Test
    void findsAFileInALibraryJar() {
        URL found = this.libraries.resource("data.txt");

        assertEquals(this.loader.findResource("data.txt"), found);
    }

    @Test
    void findsNoFileTheParentHasButNoLibraryHas() {
        URL found = this.libraries.resource("java/lang/String.class");

        assertNull(found);
    }

    @Test
    void listsOnlyTheFilesInLibraryJars() throws Exception {
        List<URL> all = Collections.list(this.libraries.resources("data.txt"));

        assertEquals(List.of(this.loader.findResource("data.txt")), all);
    }

    @Test
    void closesTheClassLoaderSoItsJarIsReleased() throws Exception {
        this.libraries.close();

        assertNull(this.loader.findResource("data.txt"));
    }
}
