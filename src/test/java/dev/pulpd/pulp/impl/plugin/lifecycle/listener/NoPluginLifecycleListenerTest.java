package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NoPluginLifecycleListenerTest {

    @Mock
    private JavaPlugin plugin;

    private NoPluginLifecycleListener listener;

    @BeforeEach
    void setUp() {
        this.listener = new NoPluginLifecycleListener();
    }

    @Test
    void ignoresTheEnabledNotification() {
        this.listener.enabled(this.plugin);

        verifyNoInteractions(this.plugin);
    }

    @Test
    void ignoresTheDisablingNotification() {
        this.listener.disabling(this.plugin);

        verifyNoInteractions(this.plugin);
    }

    @Test
    void ignoresTheDisabledNotification() {
        this.listener.disabled(this.plugin);

        verifyNoInteractions(this.plugin);
    }
}
