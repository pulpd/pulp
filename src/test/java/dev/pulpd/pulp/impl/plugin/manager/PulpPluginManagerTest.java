package dev.pulpd.pulp.impl.plugin.manager;

import dev.pulpd.pulp.impl.event.dispatch.EventDispatcher;
import dev.pulpd.pulp.impl.event.register.EventRegistrar;
import dev.pulpd.pulp.impl.event.register.HandlerUnregistrar;
import dev.pulpd.pulp.impl.plugin.late.LatePluginLoader;
import dev.pulpd.pulp.impl.plugin.lifecycle.PluginLifecycle;
import dev.pulpd.pulp.impl.plugin.manager.dependency.TransitiveDependencyCheck;
import io.papermc.paper.plugin.PermissionManager;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PulpPluginManagerTest {

    @Mock
    private PluginLifecycle lifecycle;

    @Mock
    private LatePluginLoader late;

    @Mock
    private EventDispatcher events;

    @Mock
    private EventRegistrar registrar;

    @Mock
    private HandlerUnregistrar handlers;

    @Mock
    private PermissionManager permissions;

    @Mock
    private TransitiveDependencyCheck dependencies;

    @Mock
    private JavaPlugin plugin;

    @Mock
    private Event event;

    @Mock
    private Listener listener;

    @Mock
    private EventExecutor executor;

    @Mock
    private Permission permission;

    @Mock
    private Permissible permissible;

    @Mock
    private PluginMeta meta;

    @Mock
    private PluginMeta otherMeta;

    private PulpPluginManager manager;

    @BeforeEach
    void setUp() {
        this.manager = new PulpPluginManager(this.lifecycle, this.late, this.events, this.registrar, this.handlers,
                this.permissions, this.dependencies);
    }

    @Test
    void findsAPluginThroughTheLifecycle() {
        when(this.lifecycle.plugin("Demo")).thenReturn(Optional.of(this.plugin));

        Plugin found = this.manager.getPlugin("Demo");

        assertSame(this.plugin, found);
    }

    @Test
    void returnsNullForAnUnknownPlugin() {
        when(this.lifecycle.plugin("Nope")).thenReturn(Optional.empty());

        Plugin found = this.manager.getPlugin("Nope");

        assertNull(found);
    }

    @Test
    void listsThePluginsOfTheLifecycle() {
        when(this.lifecycle.plugins()).thenReturn(List.of(this.plugin));

        Plugin[] plugins = this.manager.getPlugins();

        assertArrayEquals(new Plugin[]{this.plugin}, plugins);
    }

    @Test
    void reportsWhetherAPluginIsEnabled() {
        when(this.lifecycle.plugin("Demo")).thenReturn(Optional.of(this.plugin));
        when(this.plugin.isEnabled()).thenReturn(true);

        boolean enabled = this.manager.isPluginEnabled("Demo");

        assertTrue(enabled);
    }

    @Test
    void reportsAnUnknownPluginAsNotEnabled() {
        when(this.lifecycle.plugin("Nope")).thenReturn(Optional.empty());

        boolean enabled = this.manager.isPluginEnabled("Nope");

        assertFalse(enabled);
    }

    @Test
    void reportsWhetherAGivenPluginIsEnabled() {
        when(this.plugin.isEnabled()).thenReturn(true);

        boolean enabled = this.manager.isPluginEnabled(this.plugin);

        assertTrue(enabled);
    }

    @Test
    void reportsNoPluginAsNotEnabled() {
        boolean enabled = this.manager.isPluginEnabled((Plugin) null);

        assertFalse(enabled);
    }

    @Test
    void enablesByPluginName() {
        when(this.plugin.getName()).thenReturn("Demo");

        this.manager.enablePlugin(this.plugin);

        verify(this.lifecycle).enable("Demo");
    }

    @Test
    void disablesByPluginName() {
        when(this.plugin.getName()).thenReturn("Demo");

        this.manager.disablePlugin(this.plugin);

        verify(this.lifecycle).disable("Demo");
    }

    @Test
    void disablesEveryPlugin() {
        this.manager.disablePlugins();

        verify(this.lifecycle).disableAll();
    }

    @Test
    void firesEventsThroughTheDispatcher() {
        this.manager.callEvent(this.event);

        verify(this.events).callEvent(this.event);
    }

    @Test
    void registersListenersThroughTheRegistrar() {
        this.manager.registerEvents(this.listener, this.plugin);

        verify(this.registrar).registerEvents(this.listener, this.plugin);
    }

    @Test
    void registersASingleHandlerThroughTheRegistrar() {
        this.manager.registerEvent(Event.class, this.listener, EventPriority.HIGH, this.executor, this.plugin);

        verify(this.registrar).registerEvent(Event.class, this.listener, EventPriority.HIGH, this.executor, this.plugin);
    }

    @Test
    void registersASingleHandlerThatIgnoresCancelledEvents() {
        this.manager.registerEvent(Event.class, this.listener, EventPriority.LOW, this.executor, this.plugin, true);

        verify(this.registrar).registerEvent(Event.class, this.listener, EventPriority.LOW, this.executor, this.plugin,
                true);
    }

    @Test
    void findsAPermissionThroughThePermissionManager() {
        when(this.permissions.getPermission("a.b")).thenReturn(this.permission);

        Permission found = this.manager.getPermission("a.b");

        assertSame(this.permission, found);
    }

    @Test
    void getsDefaultPermissionsFromThePermissionManager() {
        when(this.permissions.getDefaultPermissions(true)).thenReturn(Set.of(this.permission));

        Set<Permission> defaults = this.manager.getDefaultPermissions(true);

        assertTrue(defaults.contains(this.permission));
    }

    @Test
    void getsPermissionSubscriptionsFromThePermissionManager() {
        when(this.permissions.getPermissionSubscriptions("a.b")).thenReturn(Set.of(this.permissible));

        Set<Permissible> subscriptions = this.manager.getPermissionSubscriptions("a.b");

        assertTrue(subscriptions.contains(this.permissible));
    }

    @Test
    void getsDefaultSubscriptionsFromThePermissionManager() {
        when(this.permissions.getDefaultPermSubscriptions(false)).thenReturn(Set.of(this.permissible));

        Set<Permissible> subscriptions = this.manager.getDefaultPermSubscriptions(false);

        assertTrue(subscriptions.contains(this.permissible));
    }

    @Test
    void listsThePermissionsOfThePermissionManager() {
        when(this.permissions.getPermissions()).thenReturn(Set.of(this.permission));

        Set<Permission> listed = this.manager.getPermissions();

        assertTrue(listed.contains(this.permission));
    }

    @Test
    void addsAPermission() {
        this.manager.addPermission(this.permission);

        verify(this.permissions).addPermission(this.permission);
    }

    @Test
    void addsSeveralPermissions() {
        this.manager.addPermissions(List.of(this.permission));

        verify(this.permissions).addPermissions(List.of(this.permission));
    }

    @Test
    void removesAPermission() {
        this.manager.removePermission(this.permission);

        verify(this.permissions).removePermission(this.permission);
    }

    @Test
    void removesAPermissionByName() {
        this.manager.removePermission("a.b");

        verify(this.permissions).removePermission("a.b");
    }

    @Test
    void recalculatesPermissionDefaults() {
        this.manager.recalculatePermissionDefaults(this.permission);

        verify(this.permissions).recalculatePermissionDefaults(this.permission);
    }

    @Test
    void subscribesToAPermission() {
        this.manager.subscribeToPermission("a.b", this.permissible);

        verify(this.permissions).subscribeToPermission("a.b", this.permissible);
    }

    @Test
    void unsubscribesFromAPermission() {
        this.manager.unsubscribeFromPermission("a.b", this.permissible);

        verify(this.permissions).unsubscribeFromPermission("a.b", this.permissible);
    }

    @Test
    void subscribesToDefaultPermissions() {
        this.manager.subscribeToDefaultPerms(true, this.permissible);

        verify(this.permissions).subscribeToDefaultPerms(true, this.permissible);
    }

    @Test
    void unsubscribesFromDefaultPermissions() {
        this.manager.unsubscribeFromDefaultPerms(true, this.permissible);

        verify(this.permissions).unsubscribeFromDefaultPerms(true, this.permissible);
    }

    @Test
    void clearsPermissions() {
        this.manager.clearPermissions();

        verify(this.permissions).clearPermissions();
    }

    @Test
    void asksTheDependencyCheckAboutTransitiveDependencies() {
        when(this.dependencies.isTransitive(this.meta, this.otherMeta)).thenReturn(true);

        boolean transitive = this.manager.isTransitiveDependency(this.meta, this.otherMeta);

        assertTrue(transitive);
    }

    @Test
    void doesNotUseTimings() {
        boolean timings = this.manager.useTimings();

        assertFalse(timings);
    }

    @Test
    @SuppressWarnings("removal")
    void refusesToRegisterPluginLoaders() {
        assertThrows(UnsupportedOperationException.class, () -> this.manager.registerInterface(null));
    }

    @Test
    void loadsAPluginFromItsFile() throws Exception {
        File file = new File("a.jar");
        when(this.late.load(file.toPath())).thenReturn(this.plugin);

        Plugin loaded = this.manager.loadPlugin(file);

        assertSame(this.plugin, loaded);
    }

    @Test
    void loadsThePluginsOfADirectory() {
        File directory = new File("more");
        when(this.late.loadFolder(directory.toPath())).thenReturn(List.of(this.plugin));

        Plugin[] loaded = this.manager.loadPlugins(directory);

        assertArrayEquals(new Plugin[]{this.plugin}, loaded);
    }

    @Test
    void loadsThePluginsOfSomeFiles() {
        File file = new File("a.jar");
        when(this.late.loadFiles(List.of(file.toPath()))).thenReturn(List.of(this.plugin));

        Plugin[] loaded = this.manager.loadPlugins(new File[]{file});

        assertArrayEquals(new Plugin[]{this.plugin}, loaded);
    }

    @Test
    void clearsThePluginsThenTheirPermissionsAndHandlers() {
        InOrder order = inOrder(this.lifecycle, this.permissions, this.handlers);

        this.manager.clearPlugins();

        order.verify(this.lifecycle).clear();
        order.verify(this.permissions).clearPermissions();
        order.verify(this.handlers).unregisterEverything();
    }

    @Test
    void refusesToOverrideThePermissionManager() {
        assertThrows(UnsupportedOperationException.class, () -> this.manager.overridePermissionManager(this.plugin, this.permissions));
    }
}
