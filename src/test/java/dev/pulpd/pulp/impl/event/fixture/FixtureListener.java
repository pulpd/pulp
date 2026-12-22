package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

/**
 * A listener with public and private handlers, ones with bad signatures and ones that return a
 * value.
 */
public class FixtureListener implements Listener {

    public final List<Object> received = new ArrayList<>();

    /**
     * Handles an event publicly.
     *
     * @param event the event
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPublic(FixtureEvent event) {
        this.received.add(event);
    }

    @EventHandler
    private void onPrivate(FixtureChildEvent event) {
        this.received.add(event);
    }

    /**
     * A handler with no parameter.
     */
    @EventHandler
    public void noParameter() {}

    /**
     * A handler whose parameter is not an event.
     *
     * @param text a string
     */
    // mcdev ide error is expected; deliberately invalid handler for testing
    @EventHandler
    public void notAnEvent(String text) {}

    /**
     * A handler that returns a value.
     *
     * @param event the event
     * @return a value
     */
    @EventHandler
    public String returnsValue(FixtureOrphanEvent event) {
        this.received.add(event);
        return "ignored";
    }

    /**
     * A handler that throws.
     *
     * @param event the event
     */
    @EventHandler
    @SuppressWarnings("deprecation") // intentionally deprecated for testing
    public void throwing(FixtureDeprecatedEvent event) {
        throw new IllegalStateException("handler failed");
    }

    /**
     * A method that is not a handler.
     *
     * @param event the event
     */
    public void plain(FixtureEvent event) {}
}
