package dev.pulpd.pulp.impl.event.thread;

import org.bukkit.event.Event;

/**
 * Decides whether an event may be fired from the calling thread.
 */
@FunctionalInterface
public interface EventThreadCheck {

    /**
     * Checks that an event may be fired from the calling thread.
     *
     * @param event the event about to be fired
     * @throws IllegalStateException if the event must not be fired from the calling thread
     */
    void check(Event event) throws IllegalStateException;
}
