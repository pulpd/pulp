package dev.pulpd.pulp.impl.event.scan;

import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

import java.util.Map;
import java.util.Set;

/**
 * Finds the event handlers of a listener.
 */
@FunctionalInterface
public interface ListenerScanner {

    /**
     * Finds every method of a listener that handles an event.
     *
     * @param listener the listener to look through
     * @param plugin the plugin that owns the listener
     * @return the registrations to make, grouped by the event class each one handles
     */
    Map<Class<? extends Event>, Set<RegisteredListener>> scan(Listener listener, Plugin plugin);
}
