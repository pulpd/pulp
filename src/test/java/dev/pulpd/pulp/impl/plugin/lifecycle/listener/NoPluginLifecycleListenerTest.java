package dev.pulpd.pulp.impl.plugin.lifecycle.listener;

import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NoPluginLifecycleListenerTest {

    @Mock
    private JavaPlugin plugin;

    @Test
    void ignoresEveryNotification() {
        NoPluginLifecycleListener listener = new NoPluginLifecycleListener();

        listener.enabled(this.plugin);
        listener.disabled(this.plugin);
        listener.disabled(this.plugin);

        verifyNoInteractions(this.plugin);
    }
}
