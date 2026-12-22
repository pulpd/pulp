package dev.pulpd.pulp.impl.event.fixture;

/**
 * A handler interface that returns a value, whose implementations can narrow the return type.
 */
public interface FixtureReturningHandler {

    /**
     * Handles an event.
     *
     * @param event the event
     * @return a value
     */
    Object handle(FixtureEvent event);
}
