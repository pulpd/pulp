package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * A listener that narrows its handler's return type which makes the compiler create a bridge
 * method.
 */
public class FixtureCovariantListener implements Listener, FixtureReturningHandler {

    @Override
    @EventHandler
    public String handle(FixtureEvent event) {
        return "ignored";
    }
}
