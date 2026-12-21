package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Ignores every lifecycle notification.
 */
public final class NoPluginLifecycleListener implements PluginLifecycleListener {

    /**
     * Creates a listener that does nothing.
     */
    public NoPluginLifecycleListener() {}

    @Override
    public void enabled(JavaPlugin plugin) {}

    @Override
    public void disabling(JavaPlugin plugin) {}

    @Override
    public void disabled(JavaPlugin plugin) {}
}
