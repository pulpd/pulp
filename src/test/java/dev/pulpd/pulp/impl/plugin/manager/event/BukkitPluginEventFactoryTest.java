package dev.pulpd.pulp.impl.plugin.manager.event;

import org.bukkit.Bukkit;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class BukkitPluginEventFactoryTest {

    @Mock
    private Plugin plugin;

    private BukkitPluginEventFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new BukkitPluginEventFactory();
    }

    @Test
    void buildsTheEnableEventForThePlugin() {
        try (MockedStatic<Bukkit> bukkit = Mockito.mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            PluginEnableEvent event = this.factory.enabled(this.plugin);

            assertSame(this.plugin, event.getPlugin());
        }
    }

    @Test
    void buildsTheDisableEventForThePlugin() {
        try (MockedStatic<Bukkit> bukkit = Mockito.mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            PluginDisableEvent event = this.factory.disabling(this.plugin);

            assertSame(this.plugin, event.getPlugin());
        }
    }
}
