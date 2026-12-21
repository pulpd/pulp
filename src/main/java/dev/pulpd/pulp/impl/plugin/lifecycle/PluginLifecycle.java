package dev.pulpd.pulp.impl.plugin.lifecycle;

/**
 * Loads, enables and disables the plugins on a server in dependency order.
 *
 * @apiNote Every method must be called from the server thread
 */
public interface PluginLifecycle {

    /**
     * Finds every plugin and loads it.
     *
     * <p>Failed plugins are logged and left out and so are the plugins that require it.
     */
    void loadAll();

    /**
     * Enables the loaded plugins that load at {@code STARTUP}, in load order.
     */
    void enableAll();

    /**
     * Enables the loaded plugins that load at {@code POSTWORLD}, in load order.
     */
    void enablePostWorld();

    /**
     * Disables every plugin in reverse load order and closes every class loader.
     */
    void disableAll();

    /**
     * Enables one loaded plugin.
     *
     * @param name the plugin's name
     * @return whether the plugin is now enabled; false for an unknown plugin or one that is not
     *         loaded
     */
    boolean enable(String name);

    /**
     * Disables one plugin after the plugins that require it.
     *
     * @param name the plugin's name
     * @return whether the plugin was disabled; false for an unknown plugin or one that is not
     *         enabled or loaded
     */
    boolean disable(String name);
}
