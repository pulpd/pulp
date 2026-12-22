package dev.pulpd.pulp.impl.event.scan;

import dev.pulpd.pulp.impl.event.fixture.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class MethodEventExecutorTest {

    private static MethodEventExecutor executorFor(String name, Class<? extends Event> event) throws Exception {
        return new MethodEventExecutor(FixtureListener.class.getMethod(name, event), event);
    }

    @Test
    void callsTheHandlerWithTheEvent() throws Exception {
        FixtureListener listener = new FixtureListener();
        FixtureOrphanEvent event = mock(FixtureOrphanEvent.class);

        executorFor("returnsValue", FixtureOrphanEvent.class).execute(listener, event);

        assertEquals(1, listener.received.size());
        assertSame(event, listener.received.getFirst());
    }

    @Test
    void ignoresAnEventOfAnotherClass() throws Exception {
        FixtureListener listener = new FixtureListener();

        executorFor("returnsValue", FixtureOrphanEvent.class).execute(listener, mock(FixtureEvent.class));

        assertTrue(listener.received.isEmpty());
    }

    @Test
    void acceptsASubclassOfTheEventClass() throws Exception {
        FixtureListener listener = new FixtureListener();

        executorFor("onPublic", FixtureEvent.class).execute(listener, mock(FixtureChildEvent.class));

        assertEquals(1, listener.received.size());
    }

    @Test
    @SuppressWarnings("deprecation") // FixtureDeprecatedEvent is intentionally deprecated for testing
    void wrapsAFailureOfTheHandler() throws Exception {
        MethodEventExecutor executor = executorFor("throwing", FixtureDeprecatedEvent.class);

        EventException thrown = assertThrows(EventException.class,
                () -> executor.execute(new FixtureListener(), mock(FixtureDeprecatedEvent.class)));

        assertInstanceOf(IllegalStateException.class, thrown.getCause());
    }

    @Test
    void wrapsAHandlerThatIsNotAccessible() throws Exception {
        MethodEventExecutor executor = new MethodEventExecutor(
                FixtureListener.class.getDeclaredMethod("onPrivate", FixtureChildEvent.class), FixtureChildEvent.class);

        EventException thrown = assertThrows(EventException.class,
                () -> executor.execute(new FixtureListener(), mock(FixtureChildEvent.class)));

        assertInstanceOf(IllegalAccessException.class, thrown.getCause());
    }
}
