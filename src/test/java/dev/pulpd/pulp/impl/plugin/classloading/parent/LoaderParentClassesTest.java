package dev.pulpd.pulp.impl.plugin.classloading.parent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoaderParentClassesTest {

    private LoaderParentClasses classes;

    @BeforeEach
    void setUp() {
        this.classes = new LoaderParentClasses(LoaderParentClassesTest.class.getClassLoader());
    }

    @Test
    void findsAClassTheParentHas() {
        Optional<Class<?>> found = this.classes.find("java.lang.String");

        assertEquals(String.class, found.orElseThrow());
    }

    @Test
    void findsNothingForAClassTheParentLacks() {
        Optional<Class<?>> found = this.classes.find("com.example.Missing");

        assertTrue(found.isEmpty());
    }
}
