package dev.pulpd.pulp.impl.plugin.manager.dependency;

import dev.pulpd.pulp.impl.plugin.declaration.DependencyReach;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeclaredTransitiveDependencyCheckTest {

    @Mock
    private DependencyReach reach;

    @Mock
    private PluginMeta plugin;

    @Mock
    private PluginMeta dependency;

    private DeclaredTransitiveDependencyCheck check;

    @BeforeEach
    void setUp() {
        this.check = new DeclaredTransitiveDependencyCheck(this.reach, NameKeys.lowerCase());
    }

    @Test
    void asksTheReachByNameKey() {
        when(this.plugin.getName()).thenReturn("Shop");
        when(this.dependency.getName()).thenReturn("Vault");
        when(this.reach.reaches("shop", "vault")).thenReturn(true);

        boolean transitive = this.check.isTransitive(this.plugin, this.dependency);

        assertTrue(transitive);
    }
}
