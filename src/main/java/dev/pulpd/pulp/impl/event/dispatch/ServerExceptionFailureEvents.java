package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerEventException;
import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredListener;

/**
 * Reports a failed listener as Paper's {@link ServerExceptionEvent}
 */
public final class ServerExceptionFailureEvents implements FailureEvents {

    /**
     * Creates the factory.
     */
    public ServerExceptionFailureEvents() {}

    @Override
    public Event of(String message, Throwable failure, RegisteredListener registration, Event cause) {
        return new ServerExceptionEvent(new ServerEventException(message, failure, registration.getPlugin(),
                registration.getListener(), cause));
    }
}
