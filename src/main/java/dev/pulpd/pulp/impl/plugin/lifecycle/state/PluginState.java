package dev.pulpd.pulp.impl.plugin.lifecycle.state;

/**
 * Where a plugin is in its life on the server.
 */
public enum PluginState {

    /**
     * The plugin object exists and {@code onLoad} has run, but {@code onEnable} has not.
     */
    LOADED,

    /**
     * The plugin is enabled.
     */
    ENABLED,

    /**
     * The plugin was enabled and has been disabled, and its class loader is closed.
     */
    DISABLED,

    /**
     * The plugin could not load or enable or lost a plugin it requires, and its class loader is
     * closed.
     */
    FAILED
}
