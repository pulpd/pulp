package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * An event with its own handler list for tests that require a real event class.
 */
public class FixtureEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    /**
     * Gets the list every fixture event registers in.
     *
     * @return the handler list
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
