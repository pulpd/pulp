package dev.pulpd.pulp.impl.event.register;

import dev.pulpd.pulp.impl.event.fixture.FixtureChildEvent;
import dev.pulpd.pulp.impl.event.fixture.FixtureEvent;
import dev.pulpd.pulp.impl.event.fixture.FixtureOrphanEvent;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaticHandlerListFinderTest {

    private StaticHandlerListFinder finder;

    @BeforeEach
    void setUp() {
        this.finder = new StaticHandlerListFinder();
    }

    @Test
    void findsTheListOfTheClassItself() {
        HandlerList found = this.finder.find(FixtureEvent.class);

        assertSame(FixtureEvent.getHandlerList(), found);
    }

    @Test
    void findsTheListOfASuperclass() {
        HandlerList found = this.finder.find(FixtureChildEvent.class);

        assertSame(FixtureEvent.getHandlerList(), found);
    }

    @Test
    void failsWhenNoClassInTheHierarchyHasAList() {
        IllegalPluginAccessException thrown = assertThrows(IllegalPluginAccessException.class,
                () -> this.finder.find(FixtureOrphanEvent.class));

        assertTrue(thrown.getMessage().contains("Static getHandlerList method required!"));
    }
}
