package dev.pulpd.pulp.impl.event.register;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class HandlerListUnregistrarTest {

    @Mock
    private Plugin plugin;

    private HandlerListUnregistrar unregistrar;

    @BeforeEach
    void setUp() {
        this.unregistrar = new HandlerListUnregistrar();
    }

    @Test
    void removesThePluginFromEveryHandlerList() {
        try (MockedStatic<HandlerList> lists = mockStatic(HandlerList.class)) {
            this.unregistrar.unregisterAll(this.plugin);

            lists.verify(() -> HandlerList.unregisterAll(this.plugin));
        }
    }

    @Test
    void removesEveryHandler() {
        try (MockedStatic<HandlerList> lists = mockStatic(HandlerList.class)) {
            this.unregistrar.unregisterEverything();

            lists.verify(HandlerList::unregisterAll);
        }
    }
}
