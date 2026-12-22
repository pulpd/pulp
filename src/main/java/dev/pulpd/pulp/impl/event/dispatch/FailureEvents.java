package dev.pulpd.pulp.impl.event.dispatch;

import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredListener;

/**
 * Builds the event that reports a listener that failed.
 */
@FunctionalInterface
public interface FailureEvents {

    /**
     * Creates the failure event.
     *
     * @param message what went wrong, naming the event and the plugin
     * @param failure the exception the listener threw
     * @param registration the listener that failed
     * @param cause the event that was being delivered
     * @return an event describing the failure
     */
    Event of(String message, Throwable failure, RegisteredListener registration, Event cause);
}
