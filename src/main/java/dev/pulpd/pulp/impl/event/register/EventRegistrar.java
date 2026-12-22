package dev.pulpd.pulp.impl.event.register;

import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;

/**
 * Registers a plugin's listeners so events reach them.
 */
public interface EventRegistrar {

    /**
     * Registers every event handler method of a listener.
     *
     * @param listener the listener to register
     * @param plugin the plugin that owns it, which must be enabled
     * @throws IllegalPluginAccessException if the plugin is not enabled
     */
    void registerEvents(Listener listener, Plugin plugin) throws IllegalPluginAccessException;

    /**
     * Registers one event handler for an event class, which does not ignore cancelled events.
     *
     * @param event the event class to listen for
     * @param listener the listener that owns the handler
     * @param priority when the handler runs among the others
     * @param executor calls the handler
     * @param plugin the plugin that owns the listener, which must be enabled
     * @throws IllegalPluginAccessException if the plugin is not enabled
     */
    void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority,
                       EventExecutor executor, Plugin plugin) throws IllegalPluginAccessException;

    /**
     * Registers one event handler for an event class.
     *
     * @param event the event class to listen for
     * @param listener the listener that owns the handler
     * @param priority when the handler runs among the others
     * @param executor calls the handler
     * @param plugin the plugin that owns the listener, which must be enabled
     * @param ignoreCancelled whether the handler is skipped for cancelled events
     * @throws IllegalPluginAccessException if the plugin is not enabled
     */
    void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority,
                       EventExecutor executor, Plugin plugin, boolean ignoreCancelled)
            throws IllegalPluginAccessException;
}
