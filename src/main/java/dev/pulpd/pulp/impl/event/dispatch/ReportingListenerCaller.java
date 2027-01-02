package dev.pulpd.pulp.impl.event.dispatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.slf4j.Logger;

import javax.swing.text.html.Option;
import java.util.Optional;

/**
 * Calls a listener, logs what it throws and describes a failure as an event.
 *
 * <p>An {@link AuthorNagException} is logged as a nag to the plugin's authors, once for each plugin, and is not
 * reported. A failure while delivering a {@link ServerExceptionEvent} is only logged.
 */
public final class ReportingListenerCaller implements ListenerCaller {

    private final FailureEvents failures;
    private final Logger logger;

    /**
     * Creates a caller.
     *
     * @param failures builds the event that reports a failed listener
     * @param logger where failures are logged
     */
    public ReportingListenerCaller(FailureEvents failures, Logger logger) {
        this.failures = failures;
        this.logger = logger;
    }

    @Override
    public Optional<Event> call(Event event, RegisteredListener registration) {
        try {
            registration.callEvent(event);
        } catch (AuthorNagException e) {
            nag(registration.getPlugin(), e);
        } catch (EventException | RuntimeException | LinkageError e) {
            String message = "Could not pass event " + event.getEventName() + " to "
                    + registration.getPlugin().getPluginMeta().getDisplayName();
            this.logger.error(message, e);
            if (!(event instanceof ServerExceptionEvent))
                return Optional.of(this.failures.of(message, e, registration, event));
        }
        return Optional.empty();
    }

    private void nag(Plugin plugin, AuthorNagException nag) {
        if (!plugin.isNaggable()) return;
        plugin.setNaggable(false);
        this.logger.error("Nag author(s): '{}' of '{}' about the following: {}",
                plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName(), nag.getMessage());
    }
}
