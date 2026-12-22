package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.Event;

/**
 * A generic handler interface whose implementations get a bridge method.
 *
 * @param <T> the event type
 */
public interface FixtureHandler<T extends Event> {

    /**
     * Handles an event.
     *
     * @param event the event
     */
    void handle(T event);
}
