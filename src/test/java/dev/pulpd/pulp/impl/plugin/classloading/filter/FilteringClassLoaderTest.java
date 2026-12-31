package dev.pulpd.pulp.impl.plugin.classloading.filter;

import java.net.URI;
import java.net.URL;
import java.util.Enumeration;
import java.util.List;
import dev.pulpd.pulp.impl.plugin.classloading.filter.fixture.ServingClassLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilteringClassLoaderTest {

    @Mock
    private ParentClassFilter filter;

    private URL url;

    private FilteringClassLoader loader;

    @BeforeEach
    void setUp() throws Exception {
        this.url = URI.create("file:///a.txt").toURL();
        this.loader = new FilteringClassLoader(new ServingClassLoader(this.url), this.filter);
    }

    @Test
    void passesAnAllowedClassThroughToTheParent() throws Exception {
        when(this.filter.allows("java.lang.String")).thenReturn(true);

        Class<?> loaded = this.loader.loadClass("java.lang.String");

        assertEquals(String.class, loaded);
    }

    @Test
    void reportsADeniedClassAsNotFound() {
        when(this.filter.allows("java.lang.String")).thenReturn(false);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("java.lang.String"));
    }

    @Test
    void passesAnAllowedFileThroughWithItsPathJudgedAsAName() {
        when(this.filter.allows("META-INF.services.Thing")).thenReturn(true);

        URL resource = this.loader.getResource("META-INF/services/Thing");

        assertEquals(this.url, resource);
    }

    @Test
    void hidesADeniedFile() {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);

        URL resource = this.loader.getResource("dev/pulpd/pulp/impl/X.class");

        assertNull(resource);
    }

    @Test
    void listsAnAllowedFileThroughGetResources() throws Exception {
        when(this.filter.allows("a.txt")).thenReturn(true);

        Enumeration<URL> resources = this.loader.getResources("a.txt");

        assertEquals(this.url, resources.nextElement());
    }

    @Test
    void listsNothingForADeniedFile() throws Exception {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);

        Enumeration<URL> resources = this.loader.getResources("dev/pulpd/pulp/impl/X.class");

        assertFalse(resources.hasMoreElements());
    }

    @Test
    void streamsNothingForADeniedFile() {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);

        List<URL> found = this.loader.resources("dev/pulpd/pulp/impl/X.class").toList();

        assertEquals(List.of(), found);
    }

    @Test
    void streamsAnAllowedFile() {
        when(this.filter.allows("a.txt")).thenReturn(true);

        List<URL> found = this.loader.resources("a.txt").toList();

        assertEquals(List.of(this.url), found);
    }
}
