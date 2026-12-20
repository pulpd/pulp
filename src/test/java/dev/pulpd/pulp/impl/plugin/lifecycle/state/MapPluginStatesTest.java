package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapPluginStatesTest {

    private final ManagedPlugin plugin = ManagedPlugins.managed("Shop");

    private final MapPluginStates states = new MapPluginStates(NameKeys.lowerCase());

    @Test
    void startsEveryPluginAsLoaded() {
        assertEquals(PluginState.LOADED, this.states.of(this.plugin));
    }

    @Test
    void tellsPluginsApartByNameIgnoringCase() {
        this.states.set(ManagedPlugins.managed("SHOP"), PluginState.FAILED);

        assertEquals(PluginState.FAILED, this.states.of(this.plugin));
    }

    @Test
    void remembersTheStateThatWasSet() {
        this.states.set(this.plugin, PluginState.ENABLED);

        assertEquals(PluginState.ENABLED, this.states.of(this.plugin));
    }
}
