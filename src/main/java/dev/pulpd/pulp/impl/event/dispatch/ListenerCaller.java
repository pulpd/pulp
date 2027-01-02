package dev.pulpd.pulp.impl.event.dispatch;

import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredListener;

import java.util.Optional;

/**
 * Hands an event to one listener and deals with what the listener throws.
 */
@FunctionalInterface
public interface ListenerCaller {

    /**
     * Calls one listener with an event. What the listener throws does not reach the caller, apart
     * from errors that are not a {@link LinkageError}.
     *
     * @param event the event to deliver
     * @param registration the listener to call
     * @return the event that reports the failure, which the caller must fire or empty of there is
     *         nothing to report
     */
    Optional<Event> call(Event event, RegisteredListener registration);
}
