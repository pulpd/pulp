package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ManagedPluginTest {

    @Mock
    private PluginClassLoader loader;

    @Mock
    private JavaPlugin plugin;

    private final PluginCandidate candidate = PluginCandidates.candidate("Shop");

    @Test
    void namesThePluginAfterItsCandidate() {
        assertEquals("Shop", new ManagedPlugin(this.candidate, this.loader, this.plugin).name());
    }

    @Test
    void requiresEveryComponent() {
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(null, this.loader, this.plugin));
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(this.candidate, null, this.plugin));
        assertThrows(NullPointerException.class, () -> new ManagedPlugin(this.candidate, this.loader, null));
    }
}
