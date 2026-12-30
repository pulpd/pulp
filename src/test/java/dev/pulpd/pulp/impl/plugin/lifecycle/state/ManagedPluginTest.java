package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManagedPluginTest {

    @Mock
    private PluginClassLoader loader;

    @Mock
    private JavaPlugin plugin;

    private PluginCandidate candidate;

    @BeforeEach
    void setUp() {
        this.candidate = PluginCandidates.candidate();
    }

    @Test
    void namesThePluginAfterItsCandidate() {
        when(this.candidate.descriptor().meta().getName()).thenReturn("Shop");
        ManagedPlugin managed = new ManagedPlugin(this.candidate, this.loader, this.plugin);

        String name = managed.name();

        assertEquals("Shop", name);
    }

    @Test
    void requiresACandidate() {
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(null, this.loader, this.plugin));
    }

    @Test
    void requiresALoader() {
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(this.candidate, null, this.plugin));
    }

    @Test
    void requiresAPluginObject() {
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(this.candidate, this.loader, null));
    }
}
