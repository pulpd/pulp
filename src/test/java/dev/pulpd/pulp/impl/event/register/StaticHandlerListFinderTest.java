package dev.pulpd.pulp.impl.event.register;

import dev.pulpd.pulp.impl.event.fixture.FixtureChildEvent;
import dev.pulpd.pulp.impl.event.fixture.FixtureEvent;
import dev.pulpd.pulp.impl.event.fixture.FixtureOrphanEvent;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaticHandlerListFinderTest {

    @Test
    void findsTheListOfTheClassItself() {
        assertSame(FixtureEvent.getHandlerList(), new StaticHandlerListFinder().find(FixtureEvent.class));
    }

    @Test
    void findsTheListOfASuperclass() {
        assertSame(FixtureEvent.getHandlerList(), new StaticHandlerListFinder().find(FixtureChildEvent.class));
    }

    @Test
    void failsWhenNoClassInTheHierarchyHasAList() {
        IllegalPluginAccessException thrown = assertThrows(IllegalPluginAccessException.class,
                () -> new StaticHandlerListFinder().find(FixtureOrphanEvent.class));

        assertTrue(thrown.getMessage().contains("Static getHandlerList method required!"));
    }
}
