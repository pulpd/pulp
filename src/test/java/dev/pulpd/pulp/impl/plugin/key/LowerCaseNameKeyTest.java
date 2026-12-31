package dev.pulpd.pulp.impl.plugin.key;

import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LowerCaseNameKeyTest {

    private LowerCaseNameKey keys;

    @BeforeEach
    void setUp() {
        this.keys = new LowerCaseNameKey();
    }

    @Test
    void lowercasesTheName() {
        String key = this.keys.of("WorldEdit");

        assertEquals("worldedit", key);
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void ignoresTheDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            String key = this.keys.of("TITLE");

            assertEquals("title", key);
        } finally {
            Locale.setDefault(original);
        }
    }
}
