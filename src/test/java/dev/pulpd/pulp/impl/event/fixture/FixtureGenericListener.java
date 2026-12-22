package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * A listener that implements a generic handler which makes the compiler create a bridge method.
 */
public class FixtureGenericListener implements Listener, FixtureHandler<FixtureEvent> {

    @Override
    @EventHandler
    public void handle(FixtureEvent event) {}
}
