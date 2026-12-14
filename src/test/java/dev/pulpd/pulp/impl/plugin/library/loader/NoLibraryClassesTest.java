package dev.pulpd.pulp.impl.plugin.library.loader;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoLibraryClassesTest {

    private final NoLibraryClasses libraries = new NoLibraryClasses();

    @Test
    void findsNothing() {
        assertTrue(this.libraries.find("java.lang.String").isEmpty());
    }

    @Test
    void findsNoFile() {
        assertNull(this.libraries.resource("data.txt"));
    }

    @Test
    void listsNoFiles() {
        assertFalse(this.libraries.resources("data.txt").hasMoreElements());
    }

    @Test
    void closesWithoutDoingAnything() {
        assertDoesNotThrow(this.libraries::close);
    }
}
