package dev.pulpd.pulp.impl.service.factory;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.server.ServiceRegisterEvent;
import org.bukkit.event.server.ServiceUnregisterEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class BukkitServiceFactoryTest {

    @Mock
    private Plugin plugin;

    private BukkitServiceFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new BukkitServiceFactory();
    }

    @Test
    void providerCarriesAllArguments() {
        RegisteredServiceProvider<String> made = this.factory.provider(String.class, "x", this.plugin, ServicePriority.High);

        assertEquals(String.class, made.getService());
        assertEquals("x", made.getProvider());
        assertSame(this.plugin, made.getPlugin());
        assertEquals(ServicePriority.High, made.getPriority());
    }

    @Test
    void registeredEventWrapsTheRegistration() {
        RegisteredServiceProvider<String> made =
                new RegisteredServiceProvider<>(String.class, "x", ServicePriority.Low, this.plugin);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            Event event = this.factory.registered(made);

            assertSame(made, assertInstanceOf(ServiceRegisterEvent.class, event).getProvider());
        }
    }

    @Test
    void unregisteredEventWrapsTheRegistration() {
        RegisteredServiceProvider<String> made =
                new RegisteredServiceProvider<>(String.class, "x", ServicePriority.Low, this.plugin);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            Event event = this.factory.unregistered(made);

            assertSame(made, assertInstanceOf(ServiceUnregisterEvent.class, event).getProvider());
        }
    }
}
