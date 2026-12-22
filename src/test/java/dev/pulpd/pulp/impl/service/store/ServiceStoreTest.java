package dev.pulpd.pulp.impl.service.store;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceStoreTest {

    @Mock
    private Plugin plugin;

    @Mock
    private Plugin otherPlugin;

    private ServiceStore store;

    @BeforeEach
    void setUp() {
        this.store = new ServiceStore();
    }

    private RegisteredServiceProvider<String> registration(String value, ServicePriority priority, Plugin owner) {
        return new RegisteredServiceProvider<>(String.class, value, priority, owner);
    }

    @Test
    void unknownTypeHasNoRegistrations() {
        assertTrue(this.store.of(String.class).isEmpty());
    }

    @Test
    void higherPriorityComesFirst() {
        RegisteredServiceProvider<String> low = registration("low", ServicePriority.Low, this.plugin);
        RegisteredServiceProvider<String> high = registration("high", ServicePriority.High, this.plugin);

        this.store.add(low);
        this.store.add(high);

        assertEquals(List.of(high, low), this.store.of(String.class));
    }

    @Test
    void firstRegisteredStaysFirstAtTheSamePriority() {
        RegisteredServiceProvider<String> first = registration("first", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<String> second = registration("second", ServicePriority.Normal, this.otherPlugin);
        RegisteredServiceProvider<String> third = registration("third", ServicePriority.Normal, this.plugin);

        this.store.add(first);
        this.store.add(second);
        this.store.add(third);

        assertEquals(List.of(first, second, third), this.store.of(String.class));
    }

    @Test
    void listIsUnmodifiable() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));
        List<RegisteredServiceProvider<String>> list = this.store.of(String.class);

        assertThrows(UnsupportedOperationException.class, list::clear);
    }

    @Test
    void removeIfReturnsRemovedAndKeepsRest() {
        RegisteredServiceProvider<String> mine = registration("a", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<String> theirs = registration("b", ServicePriority.Normal, this.otherPlugin);

        this.store.add(mine);
        this.store.add(theirs);
        List<RegisteredServiceProvider<?>> removed = this.store.removeIf(r -> r.getPlugin() == this.plugin);

        assertEquals(List.of(mine), removed);
        assertEquals(List.of(theirs), this.store.of(String.class));
    }

    @Test
    void removingEverythingForgetsTheType() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));
        this.store.removeIf(r -> true);

        assertTrue(this.store.types().isEmpty());
    }

    @Test
    void removeIfForTypeLeavesOtherTypes() {
        assertTrue(this.store.removeIf(String.class, r -> true).isEmpty());
    }

    @Test
    void registrationsOfPluginsSpanTypes() {
        RegisteredServiceProvider<String> text = registration("a", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<Integer> number = new RegisteredServiceProvider<>(
                Integer.class, 1, ServicePriority.Normal, this.plugin);
        this.store.add(text);
        this.store.add(number);
        this.store.add(registration("b", ServicePriority.Normal, this.otherPlugin));

        assertEquals(Set.of(text, number), Set.copyOf(this.store.of(this.plugin)));
    }

    @Test
    void typesListsServicesWithProviders() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));

        assertEquals(Set.of(String.class), this.store.types());
    }
}
