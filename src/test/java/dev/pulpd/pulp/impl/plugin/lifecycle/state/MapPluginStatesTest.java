package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class MapPluginStatesTest {

    private ManagedPlugin plugin;

    private MapPluginStates states;

    @BeforeEach
    void setUp() {
        this.plugin = ManagedPlugins.managed("Shop");
        this.states = new MapPluginStates(NameKeys.lowerCase());
    }

    @Test
    void startsEveryPluginAsLoaded() {
        PluginState state = this.states.of(this.plugin);

        assertEquals(PluginState.LOADED, state);
    }

    @Test
    void tellsPluginsApartByNameIgnoringCase() {
        this.states.set(ManagedPlugins.managed("SHOP"), PluginState.FAILED);

        PluginState state = this.states.of(this.plugin);

        assertEquals(PluginState.FAILED, state);
    }

    @Test
    void remembersTheStateThatWasSet() {
        this.states.set(this.plugin, PluginState.ENABLED);

        PluginState state = this.states.of(this.plugin);

        assertEquals(PluginState.ENABLED, state);
    }

    @Test
    void forgetsEveryStateWhenCleared() {
        this.states.set(this.plugin, PluginState.LOADED);
        this.states.clear();

        PluginState state = this.states.of(this.plugin);

        assertEquals(PluginState.LOADED, state);
    }
}
