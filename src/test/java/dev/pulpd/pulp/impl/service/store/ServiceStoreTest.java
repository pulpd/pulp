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

import static org.junit.jupiter.api.Assertions.*;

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
        List<RegisteredServiceProvider<String>> found = this.store.of(String.class);

        assertTrue(found.isEmpty());
    }

    @Test
    void higherPriorityComesFirst() {
        RegisteredServiceProvider<String> low = registration("low", ServicePriority.Low, this.plugin);
        RegisteredServiceProvider<String> high = registration("high", ServicePriority.High, this.plugin);
        this.store.add(low);
        this.store.add(high);

        List<RegisteredServiceProvider<String>> found = this.store.of(String.class);

        assertEquals(List.of(high, low), found);
    }

    @Test
    void firstRegisteredStaysFirstAtTheSamePriority() {
        RegisteredServiceProvider<String> first = registration("first", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<String> second = registration("second", ServicePriority.Normal, this.otherPlugin);
        RegisteredServiceProvider<String> third = registration("third", ServicePriority.Normal, this.plugin);
        this.store.add(first);
        this.store.add(second);
        this.store.add(third);

        List<RegisteredServiceProvider<String>> found = this.store.of(String.class);

        assertEquals(List.of(first, second, third), found);
    }

    @Test
    void listIsUnmodifiable() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));

        List<RegisteredServiceProvider<String>> list = this.store.of(String.class);

        assertThrows(UnsupportedOperationException.class, list::clear);
    }

    @Test
    void removeIfReturnsTheRemovedRegistrations() {
        RegisteredServiceProvider<String> mine = registration("a", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<String> theirs = registration("b", ServicePriority.Normal, this.otherPlugin);
        this.store.add(mine);
        this.store.add(theirs);

        List<RegisteredServiceProvider<?>> removed = this.store.removeIf(r -> r.getPlugin() == this.plugin);

        assertEquals(List.of(mine), removed);
    }

    @Test
    void removeIfKeepsTheRest() {
        RegisteredServiceProvider<String> mine = registration("a", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<String> theirs = registration("b", ServicePriority.Normal, this.otherPlugin);
        this.store.add(mine);
        this.store.add(theirs);
        this.store.removeIf(r -> r.getPlugin() == this.plugin);

        List<RegisteredServiceProvider<String>> kept = this.store.of(String.class);

        assertEquals(List.of(theirs), kept);
    }

    @Test
    void removingEverythingForgetsTheType() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));
        this.store.removeIf(r -> true);

        boolean empty = this.store.types().isEmpty();

        assertTrue(empty);
    }

    @Test
    void removeIfForTypeReturnsNothingFromAnEmptyStore() {
        List<RegisteredServiceProvider<?>> removed = this.store.removeIf(String.class, r -> true);

        assertTrue(removed.isEmpty());
    }

    @Test
    void removeIfForTypeLeavesOtherTypes() {
        RegisteredServiceProvider<Integer> other =
                new RegisteredServiceProvider<>(Integer.class, 1, ServicePriority.Normal, this.plugin);
        this.store.add(other);
        this.store.removeIf(String.class, r -> true);

        List<RegisteredServiceProvider<Integer>> kept = this.store.of(Integer.class);

        assertEquals(List.of(other), kept);
    }

    @Test
    void registrationsOfPluginsSpanTypes() {
        RegisteredServiceProvider<String> text = registration("a", ServicePriority.Normal, this.plugin);
        RegisteredServiceProvider<Integer> number = new RegisteredServiceProvider<>(
                Integer.class, 1, ServicePriority.Normal, this.plugin);
        this.store.add(text);
        this.store.add(number);
        this.store.add(registration("b", ServicePriority.Normal, this.otherPlugin));

        List<RegisteredServiceProvider<?>> found = this.store.of(this.plugin);

        assertEquals(Set.of(text, number), Set.copyOf(found));
    }

    @Test
    void typesListsServicesWithProviders() {
        this.store.add(registration("a", ServicePriority.Normal, this.plugin));

        Set<Class<?>> types = this.store.types();

        assertEquals(Set.of(String.class), types);
    }
}
