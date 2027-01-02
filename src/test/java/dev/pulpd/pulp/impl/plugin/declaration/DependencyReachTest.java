package dev.pulpd.pulp.impl.plugin.declaration;

import dev.pulpd.pulp.impl.plugin.declaration.fixture.Snapshots;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DependencyReachTest {

    @Mock
    private PluginDeclarations declarations;

    private DependencyReach reach;

    @BeforeEach
    void setUp() {
        this.reach = new DependencyReach(this.declarations);
    }

    private void declared(Declaration... plugins) {
        when(this.declarations.snapshot()).thenReturn(Snapshots.of(plugins));
    }

    @Test
    void reachesADirectDependency() {
        declared(new Declaration("shop", List.of("vault")));

        boolean reached = this.reach.reaches("shop", "vault");

        assertTrue(reached);
    }

    @Test
    void reachesThroughOtherPlugins() {
        declared(new Declaration("shop", List.of("vault")), new Declaration("vault", List.of("core")));

        boolean reached = this.reach.reaches("shop", "core");

        assertTrue(reached);
    }

    @Test
    void reachesItself() {
        declared(new Declaration("shop", List.of()));

        boolean reached = this.reach.reaches("shop", "shop");

        assertTrue(reached);
    }

    @Test
    void reachesNothingFromAPluginThatIsNotDeclared() {
        declared();

        boolean reached = this.reach.reaches("shop", "shop");

        assertFalse(reached);
    }

    @Test
    void doesNotReachAPluginThatIsNotNamed() {
        declared(new Declaration("shop", List.of("vault")));

        boolean reached = this.reach.reaches("shop", "core");

        assertFalse(reached);
    }

    @Test
    void walksACycleOnlyOnce() {
        declared(new Declaration("a", List.of("b")), new Declaration("b", List.of("a")));

        boolean reached = this.reach.reaches("a", "core");

        assertFalse(reached);
    }
}
