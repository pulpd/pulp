package dev.pulpd.pulp.impl.event.dispatch;

import org.bukkit.event.Event;

/**
 * Delivers an event to plugins that listen for it.
 */
@FunctionalInterface
public interface EventDispatcher {

    /**
     * Calls an event on every registered listener, in priority order.
     *
     * @param event the event to deliver
     * @throws IllegalStateException if a synchronous event is fired off the main thread or an
     *                               async one on it
     */
    void callEvent(Event event) throws IllegalStateException;
}
