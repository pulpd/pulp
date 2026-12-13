package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class LoaderRegistryTest {

    @Mock
    private OwnClassFinder first;

    @Mock
    private OwnClassFinder second;

    private final LoaderRegistry registry = new LoaderRegistry();

    @Test
    void getsAnyRegisteredPlugin() {
        this.registry.register("a", this.first, true);
        this.registry.register("b", this.second, false);

        assertSame(this.first, this.registry.get("a"));
        assertSame(this.second, this.registry.get("b"));
        assertNull(this.registry.get("c"));
    }

    @Test
    void listsOnlyOpenPluginsInRegistrationOrder() {
        this.registry.register("b", this.second, true);
        this.registry.register("hidden", this.first, false);
        this.registry.register("a", this.first, true);

        assertEquals(List.of("b", "a"), List.copyOf(this.registry.open().keySet()));
    }

    @Test
    void refusesTwoPluginsWithTheSameKey() {
        this.registry.register("a", this.first, true);

        assertThrows(IllegalStateException.class, () -> this.registry.register("a", this.second, true));
        assertSame(this.first, this.registry.get("a"));
    }

    @Test
    void forgetsAnUnregisteredPlugin() {
        this.registry.register("a", this.first, true);

        this.registry.unregister("a");
        this.registry.unregister("a");

        assertNull(this.registry.get("a"));
        assertEquals(0, this.registry.open().size());
    }

    @Test
    void anOpenSnapshotIgnoresLaterChanges() {
        this.registry.register("a", this.first, true);
        Map<String, OwnClassFinder> snapshot = this.registry.open();

        this.registry.register("b", this.second, true);

        assertEquals(1, snapshot.size());
    }
}
