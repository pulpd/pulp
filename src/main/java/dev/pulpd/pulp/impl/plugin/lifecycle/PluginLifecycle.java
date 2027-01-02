package dev.pulpd.pulp.impl.plugin.lifecycle;

import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Optional;

/**
 * Loads, enables and disables the plugins on a server in dependency order.
 *
 * <p>Callers must call every method from the server thread, except for {@code plugins},
 * {@code plugin}, {@code isKnown} and {@code live}, which may be called from any thread.
 */
public interface PluginLifecycle {

    /**
     * Finds every plugin and loads it.
     *
     * <p>Failed plugins are logged and left out and so are the plugins that require it.
     */
    void loadAll();

    /**
     * Loads one plugin without enabling it.
     *
     * <p>Callers must first check that the name is not already known and that every plugin it
     * requires is live. Anything the plugin throws while it is constructed or loaded is passed on,
     * including errors, so callers must handle it.
     *
     * @param candidate the plugin to load
     * @return the loaded plugin
     * @throws InvalidPluginException if the plugin cannot be constructed
     */
    JavaPlugin load(PluginCandidate candidate) throws InvalidPluginException;

    /**
     * Tells whether a plugin with this name has been loaded, ignoring case, including one that
     * later failed or was disabled.
     *
     * @param name the plugin's name
     * @return whether the name is taken
     */
    boolean isKnown(String name);

    /**
     * Lists the plugins that are loaded or enabled, in load order.
     *
     * @return a snapshot of their candidates
     */
    List<PluginCandidate> live();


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
     * Disables every plugin and forgets them all so that their names can be loaded again.
     */
    void clear();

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

    /**
     * Lists the plugins that loaded, in load order, whether they are enabled or disabled. A plugin
     * that failed to load or enable is left out.
     *
     * @return a snapshot of the plugins
     */
    List<JavaPlugin> plugins();

    /**
     * Finds a plugin that loaded, ignoring case.
     *
     * @param name the plugin's name
     * @return the plugin, or empty for an unknown plugin or one that failed to load or enable
     */
    Optional<JavaPlugin> plugin(String name);
}
