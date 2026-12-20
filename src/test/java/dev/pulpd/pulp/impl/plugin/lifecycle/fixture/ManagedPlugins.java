package dev.pulpd.pulp.impl.plugin.lifecycle.fixture;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.PluginLoadOrder;
import org.bukkit.plugin.java.JavaPlugin;

import static dev.pulpd.pulp.fixture.Mocks.lenient;
import static org.mockito.Mockito.when;

/**
 * Builds managed plugins for tests
 */
public final class ManagedPlugins {

    private ManagedPlugins() {}

    /**
     * Creates a managed plugin that loads at startup.
     *
     * @param name the plugin's name
     * @return a managed plugin with mocked class loader and plugin object
     */
    public static ManagedPlugin managed(String name) {
        return managed(PluginCandidates.candidate(name), PluginLoadOrder.STARTUP);
    }

    /**
     * Creates a managed plugin for a candidate.
     *
     * @param candidate the plugin's candidate
     * @param order order when the plugin loads
     * @return a managed plugin with mocked class loader and plugin object
     */
    public static ManagedPlugin managed(PluginCandidate candidate, PluginLoadOrder order) {
        when(candidate.descriptor().meta().getLoadOrder()).thenReturn(order);
        return new ManagedPlugin(candidate, lenient(PluginClassLoader.class), lenient(JavaPlugin.class));
    }
}
