package dev.pulpd.pulp.impl.event.fixture;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * An event with no static {@code getHandlerList} method anywhere in its hierarchy.
 */
public class FixtureOrphanEvent extends Event {

    @Override
    public @NotNull HandlerList getHandlers() {
        return new HandlerList();
    }
}
