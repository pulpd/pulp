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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDescriptorFormatTest {

    private LegacyDescriptorFormat format;

    @BeforeEach
    void setUp() {
        this.format = new LegacyDescriptorFormat();
    }

    private static byte[] yaml(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void readsPluginYml() {
        String entry = this.format.entryName();

        assertEquals("plugin.yml", entry);
    }

    @Test
    void mapsEachDependencyList() throws Exception {
        Descriptor descriptor = this.format.parse(yaml("""
                name: Shop
                version: 1.0
                main: shop.Main
                depend: [Economy]
                softdepend: [Stats]
                loadbefore: [Late]
                """));

        assertEquals(DescriptorKind.LEGACY, descriptor.kind());
        assertEquals("Shop", descriptor.name());
        assertEquals(List.of(new Dependency("Economy", true, DependencyPosition.BEFORE, true),
                new Dependency("Stats", false, DependencyPosition.BEFORE, true),
                new Dependency("Late", false, DependencyPosition.AFTER, false)),
                descriptor.dependencies());
    }

    @Test
    void rejectsAFileWithoutAName() {
        assertThrows(InvalidDescriptionException.class, () -> this.format.parse(yaml("version: 1.0\nmain: shop.Main\n")));
    }

    @Test
    void alwaysOpensTheClassLoader() throws Exception {
        Descriptor descriptor = this.format.parse(yaml("name: Shop\nversion: 1.0\nmain: shop.Main\n"));

        assertTrue(descriptor.openClassLoader());
    }
}
