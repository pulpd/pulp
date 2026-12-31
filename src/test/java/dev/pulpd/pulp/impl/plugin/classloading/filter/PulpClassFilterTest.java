package dev.pulpd.pulp.impl.plugin.classloading.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PulpClassFilterTest {

    private PulpClassFilter filter;

    @BeforeEach
    void setUp() {
        this.filter = new PulpClassFilter();
    }

    @ParameterizedTest
    @CsvSource({
            "java.lang.String,                                                  true",
            "org.bukkit.Bukkit,                                                 true",
            "com.example.MyPlugin,                                              true",
            "dev.pulpdx.Other,                                                  true",
            "dev.pulpd.pulp.api.PulpPlugin,                                     true",
            "dev.pulpd.pulp.api.event.Thing,                                    true",
            "dev.pulpd.pulp.loader.api.Pulp,                                    false",
            "dev.pulpd.pulp.loader.impl.Thing,                                  false",
            "dev.pulpd.pulp.loader.api.classloading.spi.ClassTransformer,       false",
            "dev.pulpd.pulp.apix.Thing,                                         false",
            "dev.pulpd.pulp.impl.plugin.Descriptor,                             false",
            "dev.pulpd.platform.api.PlayerService,                              false",
            "dev.pulpd.testplugins.HelloPlugin,                                 false"
    })
    void appliesTheRulesInOrder(String className, boolean expected) {
        boolean allowed = this.filter.allows(className);

        assertEquals(expected, allowed);
    }
}
