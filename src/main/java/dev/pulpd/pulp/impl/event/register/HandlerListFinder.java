package dev.pulpd.pulp.impl.event.register;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.IllegalPluginAccessException;

/**
 * Finds the {@link HandlerList} that an event class registers its listeners in.
 */
@FunctionalInterface
public interface HandlerListFinder {

    /**
     * Finds an event class's handler list.
     *
     * @param clazz the event class
     * @return the list its listeners are registered in
     * @throws IllegalPluginAccessException if neither the class nor a superclass has a {@code getHandlerList} method
     */
    HandlerList find(Class<? extends Event> clazz) throws IllegalPluginAccessException;
}
