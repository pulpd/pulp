package io.github.pulpd.pulp.impl.plugin.descriptor.format;

import java.nio.charset.StandardCharsets;
import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import org.bukkit.plugin.InvalidDescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaperDescriptorFormatTest {

    private static final String HEADER = "name: Shop\nversion: 1.0\nmain: shop.Main\n";

    private PaperDescriptorFormat format;

    @BeforeEach
    void setUp() {
        this.format = new PaperDescriptorFormat();
    }

    private Descriptor parse(String yaml) throws InvalidDescriptionException {
        return this.format.parse(yaml.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void readsPaperPluginYml() {
        assertEquals("paper-plugin.yml", this.format.entryName());
    }

    @Test
    void mapsServerDependenciesWithPapersDefaults() throws Exception {
        Descriptor descriptor = parse(HEADER + """
                dependencies:
                  server:
                    Economy:
                      load: BEFORE
                    Stats:
                      load: AFTER
                      required: false
                      join-classpath: false
                    Odd.Name:
                      required: false
                """);

        assertEquals(DescriptorKind.PAPER, descriptor.kind());
        assertEquals("Shop", descriptor.name());
        assertEquals(List.of(new Dependency("Economy", true, DependencyPosition.BEFORE, true),
                new Dependency("Stats", false, DependencyPosition.AFTER, false),
                new Dependency("Odd.Name", false, DependencyPosition.UNSPECIFIED, true)),
                descriptor.dependencies());
    }

    @Test
    void hasNoDependenciesWhenNoneAreDeclared() throws Exception {
        assertEquals(List.of(), parse(HEADER).dependencies());
    }

    @ParameterizedTest
    @ValueSource(strings = {"bootstrapper", "loader"})
    void rejectsUnsupportedKeys(String key) {
        assertThrows(InvalidDescriptionException.class, () -> parse(HEADER + key + ": shop.Other\n"));
    }

    @Test
    void rejectsAnUnknownLoadValue() {
        assertThrows(InvalidDescriptionException.class, () -> parse(HEADER + "dependencies:\n  server: \n    Economy:\n      load: SOMETIME\n"));
    }
}
