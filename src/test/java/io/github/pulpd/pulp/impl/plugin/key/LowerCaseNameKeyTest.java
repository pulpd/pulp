package io.github.pulpd.pulp.impl.plugin.key;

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
        assertEquals("worldedit", this.keys.of("WorldEdit"));
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void ignoresTheDefaultLocale() {
        Locale original = Locale.getDefault();

        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            assertEquals("title", this.keys.of("TITLE"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
