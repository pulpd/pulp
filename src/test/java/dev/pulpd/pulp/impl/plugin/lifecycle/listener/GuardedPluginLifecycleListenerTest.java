package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuardedPluginLifecycleListenerTest {

    @Mock
    private PluginLifecycleListener delegate;

    @Mock
    private Logger logger;

    @Mock
    private JavaPlugin plugin;

    @Mock
    private PluginMeta meta;

    private GuardedPluginLifecycleListener listener;

    @BeforeEach
    void setUp() {
        this.listener = new GuardedPluginLifecycleListener(this.delegate, this.logger);
    }

    @Test
    void passesTheEnabledNotificationToTheDelegate() {
        this.listener.enabled(this.plugin);

        verify(this.delegate).enabled(this.plugin);
    }

    @Test
    void passesTheDisablingNotificationToTheDelegate() {
        this.listener.disabling(this.plugin);

        verify(this.delegate).disabling(this.plugin);
    }

    @Test
    void passesTheDisabledNotificationToTheDelegate() {
        this.listener.disabled(this.plugin);

        verify(this.delegate).disabled(this.plugin);
    }

    @Test
    void logsAnEnabledNotificationThatFails() {
        IllegalStateException failure = new IllegalStateException("broken");
        stubName();
        doThrow(failure).when(this.delegate).enabled(this.plugin);

        this.listener.enabled(this.plugin);

        verify(this.logger).error("A lifecycle listener failed on '{}' for {}", "enabled", "Shop v1", failure);
    }

    @Test
    void logsADisablingNotificationThatFails() {
        IllegalStateException failure = new IllegalStateException("broken");
        stubName();
        doThrow(failure).when(this.delegate).disabling(this.plugin);

        this.listener.disabling(this.plugin);

        verify(this.logger).error("A lifecycle listener failed on '{}' for {}", "disabling", "Shop v1", failure);
    }

    @Test
    void logsADisabledNotificationThatFailsEvenForAMissingClass() {
        NoClassDefFoundError failure = new NoClassDefFoundError("com/other/Api");
        stubName();
        doThrow(failure).when(this.delegate).disabled(this.plugin);

        this.listener.disabled(this.plugin);

        verify(this.logger).error("A lifecycle listener failed on '{}' for {}", "disabled", "Shop v1", failure);
    }

    private void stubName() {
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1");
    }
}
