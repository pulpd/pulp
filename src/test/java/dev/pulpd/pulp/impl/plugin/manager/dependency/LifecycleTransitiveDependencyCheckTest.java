package dev.pulpd.pulp.impl.plugin.manager.dependency;

import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.lifecycle.PluginLifecycle;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LifecycleTransitiveDependencyCheckTest {

    @Mock
    private PluginLifecycle lifecycle;

    @Mock
    private NameKey keys;

    private LifecycleTransitiveDependencyCheck check;

    @BeforeEach
    void setUp() {
        this.check = new LifecycleTransitiveDependencyCheck(this.lifecycle, this.keys);
    }

    private PluginMeta meta(List<String> hard, List<String> soft) {
        PluginMeta meta = mock(PluginMeta.class);
        when(meta.getPluginDependencies()).thenReturn(hard);
        when(meta.getPluginSoftDependencies()).thenReturn(soft);
        return meta;
    }

    private PluginMeta named(String name) {
        PluginMeta meta = mock(PluginMeta.class);
        when(meta.getName()).thenReturn(name);
        return meta;
    }

    private void loaded(String name, PluginMeta meta) {
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getPluginMeta()).thenReturn(meta);
        when(this.lifecycle.plugin(name)).thenReturn(Optional.of(plugin));
    }

    @Test
    void findsADirectHardDependency() {
        when(this.keys.of("Core")).thenReturn("core");
        PluginMeta plugin = meta(List.of("Core"), List.of());
        PluginMeta dependency = named("Core");

        boolean transitive = this.check.isTransitive(plugin, dependency);

        assertTrue(transitive);
    }

    @Test
    void findsADirectSoftDependencyByItsNameKey() {
        when(this.keys.of("core")).thenReturn("core");
        when(this.keys.of("CORE")).thenReturn("core");
        PluginMeta plugin = meta(List.of(), List.of("CORE"));
        PluginMeta dependency = named("core");

        boolean transitive = this.check.isTransitive(plugin, dependency);

        assertTrue(transitive);
    }

    @Test
    void followsDependenciesOfDependencies() {
        when(this.keys.of("Core")).thenReturn("core");
        when(this.keys.of("Economy")).thenReturn("economy");
        loaded("Economy", meta(List.of("Core"), List.of()));
        PluginMeta plugin = meta(List.of("Economy"), List.of());
        PluginMeta dependency = named("Core");

        boolean transitive = this.check.isTransitive(plugin, dependency);

        assertTrue(transitive);
    }

    @Test
    void stopsAtADependencyThatIsNotLoaded() {
        when(this.keys.of("Core")).thenReturn("core");
        when(this.keys.of("Economy")).thenReturn("economy");
        when(this.lifecycle.plugin("Economy")).thenReturn(Optional.empty());
        PluginMeta plugin = meta(List.of("Economy"), List.of());
        PluginMeta dependency = named("Core");

        boolean transitive = this.check.isTransitive(plugin, dependency);

        assertFalse(transitive);
    }

    @Test
    void walksACycleOnlyOnce() {
        when(this.keys.of("Core")).thenReturn("core");
        when(this.keys.of("A")).thenReturn("a");
        when(this.keys.of("B")).thenReturn("b");
        loaded("A", meta(List.of("B"), List.of()));
        loaded("B", meta(List.of("A"), List.of()));
        PluginMeta plugin = meta(List.of("A"), List.of());
        PluginMeta dependency = named("Core");

        boolean transitive = this.check.isTransitive(plugin, dependency);

        assertFalse(transitive);
    }
}
