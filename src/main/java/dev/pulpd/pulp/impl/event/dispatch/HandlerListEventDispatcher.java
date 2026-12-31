package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import dev.pulpd.pulp.impl.event.thread.ServerThread;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.slf4j.Logger;

/**
 * Delivers events through the {@code HandlerList} each event class owns.
 *
 * <p>Registrations of plugins that are not enabled are skipped. A listener that throws is logged
 * and the rest still run and a {@link ServerExceptionEvent} reports it unless the failing event
 * is one itself.
 */
public final class HandlerListEventDispatcher implements EventDispatcher {

    private final ServerThread thread;
    private final FailureEvents failures;
    private final Logger logger;

    /**
     * Creates a dispatcher.
     *
     * @param thread tells which thread is the main thread
     * @param failures builds the event that reports a failed listener
     * @param logger where failures are logged
     */
    public HandlerListEventDispatcher(ServerThread thread, FailureEvents failures, Logger logger) {
        this.thread = thread;
        this.failures = failures;
        this.logger = logger;
    }

    @Override
    public void callEvent(Event event) throws IllegalStateException {
        checkThread(event);
        for (RegisteredListener registration : event.getHandlers().getRegisteredListeners())
            if (registration.getPlugin().isEnabled()) deliver(event, registration);
    }

    private void checkThread(Event event) {
        boolean primary = this.thread.isPrimary();
        if (event.isAsynchronous() && primary)
            throw new IllegalStateException(event.getEventName() + " may only be triggered asynchronously");
        if (!event.isAsynchronous() && !primary && !this.thread.isStopping())
            throw new IllegalStateException(event.getEventName() + " may only be triggered synchronously");
    }

    /**
     * Hands the event to one listener and logs a failure so that the other listeners still get the
     * event.
     *
     * @param event the event
     * @param registration the listener to call
     */
    private void deliver(Event event, RegisteredListener registration) {
        try {
            registration.callEvent(event);
        } catch (AuthorNagException e) {
            nag(registration.getPlugin(), e);
        } catch (EventException | RuntimeException | LinkageError e) {
            String message = "Could not pass event " + event.getEventName() + " to "
                    + registration.getPlugin().getPluginMeta().getDisplayName();
            this.logger.error(message, e);
            if (!(event instanceof ServerExceptionEvent))
                callEvent(this.failures.of(message, e, registration, event));
        }
    }

    private void nag(Plugin plugin, AuthorNagException nag) {
        if (!plugin.isNaggable()) return;
        plugin.setNaggable(false);
        this.logger.error("Nag author(s): '{}' of '{}' about the following: {}",
                plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName(), nag.getMessage());
    }
}
