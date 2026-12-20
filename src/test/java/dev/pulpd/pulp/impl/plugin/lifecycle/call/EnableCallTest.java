package dev.pulpd.pulp.impl.plugin.lifecycle.call;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnableCallTest {

    @Mock
    private Logger logger;

    @Mock
    private JavaPlugin plugin;

    @Mock
    private PluginMeta meta;

    @BeforeEach
    void setUp() {
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
    }

    @Test
    void logsTheStepWithThePluginsNameAndVersion() {
        new EnableCall(this.logger).run(this.plugin);

        verify(this.logger).info("Enabling {}", "Shop v1.0");
    }

    @Test
    void runsTheStepOnThePlugin() {
        new EnableCall(this.logger).run(this.plugin);

        verify(this.plugin).setEnabled(true);
    }
}
