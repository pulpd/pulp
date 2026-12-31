package dev.pulpd.pulp.impl.bridge.lifecycle;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import org.bukkit.plugin.Plugin;

/**
 * A plugin's lifecycle event manager that refuses every handler with
 * {@link UnsupportedOperationException}.
 */
public final class UnsupportedLifecycleEventManager implements LifecycleEventManager<Plugin> {

    /**
     * Creates the manager.
     */
    public UnsupportedLifecycleEventManager() {}

    @Override
    public void registerEventHandler(LifecycleEventHandlerConfiguration<? super Plugin> handlerConfiguration) {
        throw new UnsupportedOperationException("Lifecycle events are not supported by Pulp");
    }
}
