package dev.pulpd.pulp.impl.plugin.lifecycle.state;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Remembers the state of each plugin in a concurrent map keyed by plugin name.
 */
public final class MapPluginStates implements PluginStates {

    private final Map<String, PluginState> states = new ConcurrentHashMap<>();
    private final NameKey keys;

    /**
     * Creates an empty set of states, which plugins told apart by their name in lower case.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public MapPluginStates() {
        this(new LowerCaseNameKey());
    }

    /**
     * Creates an empty set of states with its dependency injected.
     *
     * @param keys turns plugin names into map keys
     */
    MapPluginStates(NameKey keys) {
        this.keys = keys;
    }

    @Override
    public PluginState of(ManagedPlugin plugin) {
        return this.states.getOrDefault(this.keys.of(plugin.name()), PluginState.LOADED);
    }

    @Override
    public void set(ManagedPlugin plugin, PluginState state) {
        this.states.put(this.keys.of(plugin.name()), state);
    }

    @Override
    public void clear() {
        this.states.clear();
    }
}
