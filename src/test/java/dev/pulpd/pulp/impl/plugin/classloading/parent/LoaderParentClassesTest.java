package dev.pulpd.pulp.impl.plugin.classloading.parent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoaderParentClassesTest {

    private final LoaderParentClasses classes = new LoaderParentClasses(LoaderParentClassesTest.class.getClassLoader());

    @Test
    void findsAClassTheParentHas() {
        assertEquals(String.class, this.classes.find("java.lang.String").orElseThrow());
    }

    @Test
    void findsNothingForAClassTheParentLacks() {
        assertTrue(this.classes.find("com.example.Missing").isEmpty());
    }
}
