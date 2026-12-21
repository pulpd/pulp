package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

/**
 * Passes notifications to another listener and logs the failure instead of throwing so that a
 * listener that breaks cannot leave a plugin's class loader open.
 */
public final class GuardedPluginLifecycleListener implements PluginLifecycleListener {

    private final PluginLifecycleListener delegate;
    private final Logger logger;

    /**
     * Creates a guard.
     *
     * @param delegate the listener to protect the lifecycle from
     * @param logger where a failure of the listener is logged
     */
    public GuardedPluginLifecycleListener(PluginLifecycleListener delegate, Logger logger) {
        this.delegate = delegate;
        this.logger = logger;
    }

    @Override
    public void enabled(JavaPlugin plugin) {
        try {
            this.delegate.enabled(plugin);
        } catch (RuntimeException | LinkageError e) {
            report("enabled", plugin, e);
        }
    }

    @Override
    public void disabling(JavaPlugin plugin) {
        try {
            this.delegate.disabling(plugin);
        } catch (RuntimeException | LinkageError e) {
            report("disabling", plugin, e);
        }
    }

    @Override
    public void disabled(JavaPlugin plugin) {
        try {
            this.delegate.disabled(plugin);
        } catch (RuntimeException | LinkageError e) {
            report("disabled", plugin, e);
        }
    }

    private void report(String notification, JavaPlugin plugin, Throwable failure) {
        this.logger.error("A lifecycle listener failed on '{}' for {}", notification,
                plugin.getPluginMeta().getDisplayName(), failure);
    }
}
