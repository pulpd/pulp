package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LoaderRegistryTest {

    @Mock
    private OwnClassFinder first;

    @Mock
    private OwnClassFinder second;

    private LoaderRegistry registry;

    @BeforeEach
    void setUp() {
        this.registry = new LoaderRegistry();
    }

    @Test
    void getsAnOpenPlugin() {
        this.registry.register("a", this.first, true);

        OwnClassFinder found = this.registry.get("a");

        assertSame(this.first, found);
    }

    @Test
    void getsAPluginThatIsNotOpen() {
        this.registry.register("b", this.second, false);

        OwnClassFinder found = this.registry.get("b");

        assertSame(this.second, found);
    }

    @Test
    void getsNothingForAPluginThatIsNotRegistered() {
        this.registry.register("a", this.first, true);

        OwnClassFinder found = this.registry.get("c");

        assertNull(found);
    }

    @Test
    void listsOnlyOpenPluginsInRegistrationOrder() {
        this.registry.register("b", this.second, true);
        this.registry.register("hidden", this.first, false);
        this.registry.register("a", this.first, true);

        Map<String, OwnClassFinder> open = this.registry.open();

        assertEquals(List.of("b", "a"), List.copyOf(open.keySet()));
    }

    @Test
    void refusesTwoPluginsWithTheSameKey() {
        this.registry.register("a", this.first, true);

        assertThrows(IllegalStateException.class, () -> this.registry.register("a", this.second, true));
    }

    @Test
    void keepsTheFirstPluginWhenAKeyIsTaken() {
        this.registry.register("a", this.first, true);

        assertThrows(IllegalStateException.class, () -> this.registry.register("a", this.second, true));

        assertSame(this.first, this.registry.get("a"));
    }

    @Test
    void forgetsAnUnregisteredPlugin() {
        this.registry.register("a", this.first, true);
        this.registry.unregister("a");

        OwnClassFinder found = this.registry.get("a");

        assertNull(found);
    }

    @Test
    void doesNotListAnUnregisteredPlugin() {
        this.registry.register("a", this.first, true);
        this.registry.unregister("a");

        int open = this.registry.open().size();

        assertEquals(0, open);
    }

    @Test
    void ignoresUnregisteringAPluginTwice() {
        this.registry.register("a", this.first, true);
        this.registry.unregister("a");

        assertDoesNotThrow(() -> this.registry.unregister("a"));
    }

    @Test
    void anOpenSnapshotIgnoresLaterChanges() {
        this.registry.register("a", this.first, true);
        Map<String, OwnClassFinder> snapshot = this.registry.open();

        this.registry.register("b", this.second, true);

        assertEquals(1, snapshot.size());
    }
}
