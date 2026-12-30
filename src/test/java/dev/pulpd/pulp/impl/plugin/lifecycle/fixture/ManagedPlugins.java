package dev.pulpd.pulp.impl.plugin.lifecycle.fixture;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.java.JavaPlugin;

import static org.mockito.Mockito.mock;

/**
 * Builds managed plugins for tests.
 */
public final class ManagedPlugins {

    private ManagedPlugins() {}

    /**
     * Creates a named managed plugin.
     *
     * @param name the plugin's name
     * @return a managed plugin with mocked class loader and plugin object
     */
    public static ManagedPlugin managed(String name) {
        return managed(PluginCandidates.candidate(name));
    }

    /**
     * Creates a managed plugin for a candidate.
     *
     * @param candidate the plugin's candidate
     * @return a managed plugin with mocked class loader and plugin object
     */
    public static ManagedPlugin managed(PluginCandidate candidate) {
        return new ManagedPlugin(candidate, mock(PluginClassLoader.class), mock(JavaPlugin.class));
    }
}
