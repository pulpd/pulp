package dev.pulpd.pulp.impl.plugin.lifecycle.transition;

import dev.pulpd.pulp.impl.plugin.lifecycle.call.PluginCall;
import dev.pulpd.pulp.impl.plugin.lifecycle.listener.PluginLifecycleListener;
import dev.pulpd.pulp.impl.plugin.lifecycle.release.PluginRelease;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import org.slf4j.Logger;

/**
 * Enables and disables plugins in the specified order: enable, then notify; notify, then disable,
 * then notify, then close the class loader.
 */
public final class ReleasingPluginTransitions implements PluginTransitions {

    private final PluginCall enableCall;
    private final PluginCall disableCall;
    private final PluginRelease release;
    private final PluginStates states;
    private final PluginLifecycleListener listener;
    private final Logger logger;

    /**
     * Creates the transitions.
     *
     * @param enableCall enables a plugin
     * @param disableCall disables a plugin
     * @param release closes a plugin's class loader
     * @param states remembers each plugin's state
     * @param listener hears about each plugin's state
     * @param logger where failures are logged
     */
    public ReleasingPluginTransitions(PluginCall enableCall, PluginCall disableCall, PluginRelease release,
                                      PluginStates states, PluginLifecycleListener listener, Logger logger) {
        this.enableCall = enableCall;
        this.disableCall = disableCall;
        this.release = release;
        this.states = states;
        this.listener = listener;
        this.logger = logger;
    }

    @Override
    public boolean enable(ManagedPlugin plugin) {
        try {
            this.enableCall.run(plugin.plugin());
        } catch (RuntimeException | LinkageError e) {
            this.logger.error("Error occurred while enabling {} (is it up to date?)", plugin.name(), e);
            this.listener.disabling(plugin.plugin());
            runDisableCall(plugin);
            this.states.set(plugin, PluginState.FAILED);
            this.listener.disabled(plugin.plugin());
            return false;
        }
        this.states.set(plugin, PluginState.ENABLED);
        this.listener.enabled(plugin.plugin());
        return true;
    }

    @Override
    public void disable(ManagedPlugin plugin) {
        if (this.states.of(plugin) == PluginState.ENABLED) {
            this.listener.disabling(plugin.plugin());
            runDisableCall(plugin);
            this.states.set(plugin, PluginState.DISABLED);
            this.listener.disabled(plugin.plugin());
        } else {
            this.states.set(plugin, PluginState.DISABLED);
        }
        this.release.release(plugin.loader());
    }

    @Override
    public void fail(ManagedPlugin plugin) {
        this.states.set(plugin, PluginState.FAILED);
        this.release.release(plugin.loader());
    }

    private void runDisableCall(ManagedPlugin plugin) {
        try {
            this.disableCall.run(plugin.plugin());
        } catch (RuntimeException | LinkageError e) {
            this.logger.error("Error occurred while disabling {} (is it up to date?)", plugin.name(), e);
        }
    }
}
