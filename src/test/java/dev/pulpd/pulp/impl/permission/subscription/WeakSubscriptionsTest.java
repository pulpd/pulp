package dev.pulpd.pulp.impl.permission.subscription;

import org.bukkit.permissions.Permissible;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WeakSubscriptionsTest {

    @Mock
    private Permissible first;

    @Mock
    private Permissible second;

    private WeakSubscriptions<String> subscriptions;

    @BeforeEach
    void setUp() {
        this.subscriptions = new WeakSubscriptions<>(HashSet::new);
    }

    @Test
    void snapshotOfAnUnknownKeyIsEmpty() {
        Set<Permissible> snapshot = this.subscriptions.snapshot("a");

        assertTrue(snapshot.isEmpty());
    }

    @Test
    void subscribedPermissiblesAreListed() {
        this.subscriptions.subscribe("a", this.first);
        this.subscriptions.subscribe("a", this.second);

        Set<Permissible> snapshot = this.subscriptions.snapshot("a");

        assertEquals(Set.of(this.first, this.second), snapshot);
    }

    @Test
    void snapshotIsUnmodifiable() {
        this.subscriptions.subscribe("a", this.first);

        Set<Permissible> snapshot = this.subscriptions.snapshot("a");

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(this.second));
    }

    @Test
    void unsubscribeRemovesOneFollower() {
        this.subscriptions.subscribe("a", this.first);
        this.subscriptions.subscribe("a", this.second);
        this.subscriptions.unsubscribe("a", this.first);

        Set<Permissible> found = this.subscriptions.snapshot("a");

        assertEquals(Set.of(this.second), found);
    }

    @Test
    void unsubscribeLastFollowerForgetsKey() {
        this.subscriptions.subscribe("a", this.first);
        this.subscriptions.unsubscribe("a", this.first);

        Set<Permissible> found = this.subscriptions.snapshot("a");

        assertTrue(found.isEmpty());
    }

    @Test
    void unsubscribeFromUnknownKeyDoesNothing() {
        this.subscriptions.unsubscribe("a", this.first);

        Set<Permissible> found = this.subscriptions.snapshot("a");

        assertTrue(found.isEmpty());
    }
}
