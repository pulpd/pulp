package dev.pulpd.pulp.impl.plugin.classloading.filter;

import java.net.URI;
import java.net.URL;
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

        assertEquals(String.class, this.loader.loadClass("java.lang.String"));
    }

    @Test
    void reportsADeniedClassAsNotFound() {
        when(this.filter.allows("java.lang.String")).thenReturn(false);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("java.lang.String"));
    }

    @Test
    void passesAnAllowedFileThroughWithItsPathJudgedAsAName() {
        when(this.filter.allows("META-INF.services.Thing")).thenReturn(true);

        assertEquals(this.url, this.loader.getResource("META-INF/services/Thing"));
    }

    @Test
    void hidesADeniedFile() {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);

        assertNull(this.loader.getResource("dev/pulpd/pulp/impl/X.class"));
    }

    @Test
    void listsAnAllowedFileThroughGetResources() throws Exception {
        when(this.filter.allows("a.txt")).thenReturn(true);

        assertEquals(this.url, this.loader.getResources("a.txt").nextElement());
    }

    @Test
    void listsNothingForADeniedFile() throws Exception {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);

        assertFalse(this.loader.getResources("dev/pulpd/pulp/impl/X.class").hasMoreElements());
    }

    @Test
    void streamsNothingForADeniedFile() {
        when(this.filter.allows("dev.pulpd.pulp.impl.X.class")).thenReturn(false);
        assertEquals(List.of(), this.loader.resources("dev/pulpd/pulp/impl/X.class").toList());
    }

    @Test
    void streamsAnAllowedFile() {
        when(this.filter.allows("a.txt")).thenReturn(true);
        assertEquals(List.of(this.url), this.loader.resources("a.txt").toList());
    }
}
