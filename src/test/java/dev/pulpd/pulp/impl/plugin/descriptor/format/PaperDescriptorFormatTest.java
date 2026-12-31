package dev.pulpd.pulp.impl.plugin.descriptor.format;

import java.nio.charset.StandardCharsets;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import org.bukkit.plugin.InvalidDescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        String entry = this.format.entryName();

        assertEquals("paper-plugin.yml", entry);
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
        Descriptor descriptor = parse(HEADER);

        assertEquals(List.of(), descriptor.dependencies());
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

    @Test
    void readsAnOpenClassLoaderSetToTrue() throws Exception {
        Descriptor descriptor = parse(HEADER + "has-open-classloader: true\n");

        assertTrue(descriptor.openClassLoader());
    }

    @Test
    void readsAnOpenClassLoaderSetToFalse() throws Exception {
        Descriptor descriptor = parse(HEADER + "has-open-classloader: false\n");

        assertFalse(descriptor.openClassLoader());
    }

    @Test
    void isolatesThePluginWhenTheKeyIsMissing() throws Exception {
        Descriptor descriptor = parse(HEADER);

        assertFalse(descriptor.openClassLoader());
    }
}
