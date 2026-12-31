package dev.pulpd.pulp.impl.bridge.lifecycle;

import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class UnsupportedLifecycleEventManagerTest {

    @Mock
    private LifecycleEventHandlerConfiguration<Plugin> configuration;

    private UnsupportedLifecycleEventManager manager;

    @BeforeEach
    void setUp() {
        this.manager = new UnsupportedLifecycleEventManager();
    }

    @Test
    void refusesEveryHandler() {
        assertThrows(UnsupportedOperationException.class,
                () -> this.manager.registerEventHandler(this.configuration));
    }
}
