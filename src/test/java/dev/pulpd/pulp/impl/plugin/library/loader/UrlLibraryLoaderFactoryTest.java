package dev.pulpd.pulp.impl.plugin.library.loader;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlLibraryLoaderFactoryTest {

    private final ClassLoader parent = UrlLibraryLoaderFactoryTest.class.getClassLoader();

    @TempDir
    private Path folder;

    @Mock
    private LibraryClassesConstructor constructor;

    @Mock
    private LibraryClasses libraries;

    private UrlLibraryLoaderFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new UrlLibraryLoaderFactory(this.parent, this.constructor);
    }

    @Test
    void createsAClassLoaderNamedAfterThePluginOverTheJarsWithTheGivenParent() throws Exception {
        Path first = this.folder.resolve("a.jar");
        Path second = this.folder.resolve("b.jar");
        ArgumentCaptor<URLClassLoader> created = ArgumentCaptor.forClass(URLClassLoader.class);
        when(this.constructor.create(created.capture())).thenReturn(this.libraries);

        LibraryClasses result = this.factory.create("Shop", List.of(first, second));

        assertSame(this.libraries, result);
        try (URLClassLoader loader = created.getValue()) {
            assertEquals("Shop-libraries", loader.getName());
            assertSame(this.parent, loader.getParent());
            assertArrayEquals(new URL[] {first.toUri().toURL(), second.toUri().toURL()}, loader.getURLs());
        }
    }
}
