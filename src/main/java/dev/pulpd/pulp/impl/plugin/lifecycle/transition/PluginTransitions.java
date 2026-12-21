package dev.pulpd.pulp.impl.plugin.lifecycle.transition;

import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;

/**
 * Moves one plugin from one state to the next and tells the listener.
 */
public interface PluginTransitions {

    /**
     * Enables a plugin.
     *
     * <p>If {@code onEnable} fails, the failure is logged and the plugin is disabled again. The
     * plugin is marked {@code FAILED}, and its class loader stays open so the caller can first
     * deal with plugins that need it.
     *
     * @param plugin a plugin that is {@code LOADED}
     * @return whether the plugin is now {@code ENABLED}
     */
    boolean enable(ManagedPlugin plugin);

    /**
     * Disables a plugin and closes its class loader.
     *
     * <p>A plugin that was never enabled only has its loader closed. A failure in
     * {@code onDisable} is logged and does not stop the rest.
     *
     * @param plugin a plugin that is {@code ENABLED} or {@code LOADED}
     */
    void disable(ManagedPlugin plugin);

    /**
     * Marks a plugin {@code FAILED} and closes its class loader.
     *
     * @param plugin the plugin that cannot be used
     */
    void fail(ManagedPlugin plugin);
}
