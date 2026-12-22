package dev.pulpd.pulp.impl.event.scan;

import dev.pulpd.pulp.impl.event.fixture.FixtureEvent;
import dev.pulpd.pulp.impl.event.fixture.FixtureListener;
import dev.pulpd.pulp.impl.event.fixture.FixtureOrphanEvent;
import org.bukkit.plugin.EventExecutor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ApiHandlerExecutorFactoryTest {

    @Mock
    private Logger logger;

    @Test
    void usesPapersExecutorForAVoidHandler() throws Exception {
        EventExecutor executor = new ApiHandlerExecutorFactory(this.logger)
                .create(FixtureListener.class.getMethod("onPublic", FixtureEvent.class), FixtureEvent.class);

        assertNotNull(executor);
        assertNotSame(MethodEventExecutor.class, executor.getClass());
        verifyNoInteractions(this.logger);
    }

    @Test
    void warnsAndUsesTheMethodExecutorForAHandlerThatReturnsAValue() throws Exception {
        EventExecutor executor = new ApiHandlerExecutorFactory(this.logger).create(
                FixtureListener.class.getMethod("returnsValue", FixtureOrphanEvent.class), FixtureOrphanEvent.class);

        assertInstanceOf(MethodEventExecutor.class, executor);
        verify(this.logger).warn("{}.{} returns {} but is an event handler, so the value is ignored",
                FixtureListener.class.getName(), "returnsValue", String.class.getName());
    }
}
