package dev.pulpd.pulp.impl.plugin.library.loader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.Enumeration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoLibraryClassesTest {

    private NoLibraryClasses libraries;

    @BeforeEach
    void setUp() {
        this.libraries = new NoLibraryClasses();
    }

    @Test
    void findsNothing() {
        Optional<Class<?>> found = this.libraries.find("java.lang.String");

        assertTrue(found.isEmpty());
    }

    @Test
    void findsNoFile() {
        URL found = this.libraries.resource("data.txt");

        assertNull(found);
    }

    @Test
    void listsNoFiles() {
        Enumeration<URL> found = this.libraries.resources("data.txt");

        assertFalse(found.hasMoreElements());
    }

    @Test
    void closesWithoutDoingAnything() {
        assertDoesNotThrow(this.libraries::close);
    }
}
