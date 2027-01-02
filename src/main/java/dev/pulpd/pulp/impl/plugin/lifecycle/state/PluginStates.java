package dev.pulpd.pulp.impl.plugin.lifecycle.state;

/**
 * Remembers the state of each managed plugin.
 */
public interface PluginStates {

    /**
     * Returns a plugin's state.
     *
     * @param plugin the plugin to look up
     * @return the plugin's state, or {@link PluginState#LOADED} if none was set
     */
    PluginState of(ManagedPlugin plugin);

    /**
     * Sets a plugin's state.
     *
     * @param plugin the plugin to change
     * @param state the plugin's new state
     */
    void set(ManagedPlugin plugin, PluginState state);

    /**
     * Forgets every state that was set.
     */
    void clear();
}
