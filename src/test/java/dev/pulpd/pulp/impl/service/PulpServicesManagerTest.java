package dev.pulpd.pulp.impl.service;

import dev.pulpd.pulp.impl.event.dispatch.EventDispatcher;
import dev.pulpd.pulp.impl.service.factory.ServiceFactory;
import dev.pulpd.pulp.impl.service.store.ServiceStore;
import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PulpServicesManagerTest {

    @Mock
    private ServiceStore store;

    @Mock
    private ServiceFactory factory;

    @Mock
    private EventDispatcher events;

    @Mock
    private Plugin plugin;

    @Mock
    private RegisteredServiceProvider<String> registration;

    @Mock
    private Event event;

    private PulpServicesManager manager;

    @BeforeEach
    void setUp() {
        this.manager = new PulpServicesManager(this.store, this.factory, this.events);
    }

    @Test
    void registerStoresThenAnnounces() {
        when(this.factory.provider(String.class, "x", this.plugin, ServicePriority.High)).thenReturn(this.registration);
        when(this.factory.registered(this.registration)).thenReturn(this.event);

        this.manager.register(String.class, "x", this.plugin, ServicePriority.High);

        InOrder order = inOrder(this.store, this.events);
        order.verify(this.store).add(this.registration);
        order.verify(this.events).callEvent(this.event);
    }

    private void storeRemoves(RegisteredServiceProvider<?> removed) {
        when(this.store.removeIf(any())).thenReturn(List.of(removed));
        when(this.factory.unregistered(removed)).thenReturn(this.event);
    }

    @Test
    void unregisterAllAnnouncesEachRemoval() {
        storeRemoves(this.registration);

        this.manager.unregisterAll(this.plugin);

        verify(this.events).callEvent(this.event);
    }

    @Test
    void unregisterProviderAnnouncesEachRemoval() {
        storeRemoves(this.registration);

        this.manager.unregister("x");

        verify(this.events).callEvent(this.event);
    }

    @Test
    void unregisterByTypeAnnouncesEachRemoval() {
        when(this.store.removeIf(any(), any())).thenReturn(List.of(this.registration));
        when(this.factory.unregistered(this.registration)).thenReturn(this.event);

        this.manager.unregister(String.class, "x");

        verify(this.events).callEvent(this.event);
    }

    @Test
    void unregisterAnnouncesNothingWhenNothingRemoved() {
        when(this.store.removeIf(any())).thenReturn(List.of());

        this.manager.unregister("x");

        verify(this.events, never()).callEvent(any());
    }

    @Test
    void registrationIsTheFirstOfTheType() {
        when(this.store.of(String.class)).thenReturn(List.of(this.registration));

        RegisteredServiceProvider<String> first = this.manager.getRegistration(String.class);

        assertSame(this.registration, first);
    }

    @Test
    void registrationIsNullWhenNoneExist() {
        when(this.store.of(String.class)).thenReturn(List.of());

        RegisteredServiceProvider<String> first = this.manager.getRegistration(String.class);

        assertNull(first);
    }

    @Test
    void loadIsNullWhenNoneExist() {
        when(this.store.of(String.class)).thenReturn(List.of());

        String loaded = this.manager.load(String.class);

        assertNull(loaded);
    }

    @Test
    void loadReturnsTheBestProvider() {
        when(this.registration.getProvider()).thenReturn("x");
        when(this.store.of(String.class)).thenReturn(List.of(this.registration));

        String loaded = this.manager.load(String.class);

        assertEquals("x", loaded);
    }

    @Test
    void registrationsOfTypeComeFromStore() {
        when(this.store.of(String.class)).thenReturn(List.of(this.registration));

        Collection<RegisteredServiceProvider<String>> registrations = this.manager.getRegistrations(String.class);

        assertEquals(List.of(this.registration), registrations);
    }

    @Test
    void registrationsOfPluginComeFromStore() {
        when(this.store.of(this.plugin)).thenReturn(List.of(this.registration));

        List<RegisteredServiceProvider<?>> registrations = this.manager.getRegistrations(this.plugin);

        assertEquals(List.of(this.registration), registrations);
    }

    @Test
    void knownServicesComeFromStore() {
        when(this.store.types()).thenReturn(Set.of(String.class));

        Collection<Class<?>> known = this.manager.getKnownServices();

        assertEquals(Set.of(String.class), Set.copyOf(known));
    }

    @Test
    void providedForIsTrueWhenAProviderExists() {
        when(this.store.of(String.class)).thenReturn(List.of(this.registration));

        boolean provided = this.manager.isProvidedFor(String.class);

        assertTrue(provided);
    }

    @Test
    void providedForIsFalseWhenNoProviderExists() {
        when(this.store.of(Integer.class)).thenReturn(List.of());

        boolean provided = this.manager.isProvidedFor(Integer.class);

        assertFalse(provided);
    }
}
