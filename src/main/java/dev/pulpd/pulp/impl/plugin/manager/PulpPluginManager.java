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
import org.bukkit.plugin.*;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Gives plugins Bukkit's plugin manager, delegating each job to Pulp's respective handler.
 *
 * <p>{@code loadPlugin} and {@code loadPlugins} load plugins without enabling them.
 * {@code registerInterface} and {@code overridePermissionManager} throw
 * {@link UnsupportedOperationException}.
 *
 * <p>Plugin methods must be called from the server thread, except {@code getPlugin},
 * {@code getPlugins} and {@code isPluginEnabled}, which may be called from any thread.
 */
public final class PulpPluginManager implements PluginManager {

    private final PluginLifecycle lifecycle;
    private final LatePluginLoader late;
    private final EventDispatcher events;
    private final EventRegistrar registrar;
    private final HandlerUnregistrar handlers;
    private final PermissionManager permissions;
    private final TransitiveDependencyCheck dependencies;

    /**
     * Creates the manager.
     *
     * @param lifecycle loads, enables and disables plugins and lists them
     * @param late loads plugins from files after startup
     * @param events delivers events to listeners
     * @param registrar registers event handlers
     * @param handlers removes event handlers
     * @param permissions keeps the permissions and their defaults
     * @param dependencies tells whether one plugin depends on another
     */
    public PulpPluginManager(PluginLifecycle lifecycle, LatePluginLoader late, EventDispatcher events,
                             EventRegistrar registrar, HandlerUnregistrar handlers, PermissionManager permissions,
                             TransitiveDependencyCheck dependencies) {
        this.lifecycle = lifecycle;
        this.late = late;
        this.events = events;
        this.registrar = registrar;
        this.handlers = handlers;
        this.permissions = permissions;
        this.dependencies = dependencies;
    }

    @Override
    @Deprecated(forRemoval = true)
    @SuppressWarnings("removal")
    public void registerInterface(Class<? extends PluginLoader> loader) throws IllegalArgumentException {
        throw unsupported("Registering plugin loaders");
    }

    @Override
    public @Nullable Plugin getPlugin(String name) {
        return this.lifecycle.plugin(name).orElse(null);
    }

    @Override
    public Plugin[] getPlugins() {
        return this.lifecycle.plugins().toArray(Plugin[]::new);
    }

    @Override
    public boolean isPluginEnabled(String name) {
        return isPluginEnabled(getPlugin(name));
    }

    @Override
    public boolean isPluginEnabled(@Nullable Plugin plugin) {
        return plugin != null && plugin.isEnabled();
    }

    @Override
    public @Nullable Plugin loadPlugin(File file) throws InvalidPluginException, InvalidDescriptionException {
        return this.late.load(file.toPath());
    }

    @Override
    public Plugin[] loadPlugins(File directory) {
        return this.late.loadFolder(directory.toPath()).toArray(Plugin[]::new);
    }

    @Override
    public Plugin[] loadPlugins(File[] files) {
        return this.late.loadFiles(Arrays.stream(files).map(File::toPath).toList()).toArray(Plugin[]::new);
    }

    @Override
    public void disablePlugins() {
        this.lifecycle.disableAll();
    }

    @Override
    public void clearPlugins() {
        this.lifecycle.clear();
        this.permissions.clearPermissions();
        this.handlers.unregisterEverything();
    }

    @Override
    public void callEvent(Event event) throws IllegalStateException {
        this.events.callEvent(event);
    }

    @Override
    public void registerEvents(Listener listener, Plugin plugin) {
        this.registrar.registerEvents(listener, plugin);
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin) {
        this.registrar.registerEvent(event, listener, priority, executor, plugin);
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin, boolean ignoreCancelled) {
        this.registrar.registerEvent(event, listener, priority, executor, plugin, ignoreCancelled);
    }

    @Override
    public void enablePlugin(Plugin plugin) {
        this.lifecycle.enable(plugin.getName());
    }

    @Override
    public void disablePlugin(Plugin plugin) {
        this.lifecycle.disable(plugin.getName());
    }

    @Override
    public @Nullable Permission getPermission(String name) {
        return this.permissions.getPermission(name);
    }

    @Override
    public void addPermission(Permission permission) {
        this.permissions.addPermission(permission);
    }

    @Override
    public void removePermission(Permission permission) {
        this.permissions.removePermission(permission);
    }

    @Override
    public void removePermission(String name) {
        this.permissions.removePermission(name);
    }

    @Override
    public Set<Permission> getDefaultPermissions(boolean op) {
        return this.permissions.getDefaultPermissions(op);
    }

    @Override
    public void recalculatePermissionDefaults(Permission permission) {
        this.permissions.recalculatePermissionDefaults(permission);
    }

    @Override
    public void subscribeToPermission(String permission, Permissible permissible) {
        this.permissions.subscribeToPermission(permission, permissible);
    }

    @Override
    public void unsubscribeFromPermission(String permission, Permissible permissible) {
        this.permissions.unsubscribeFromPermission(permission, permissible);
    }

    @Override
    public Set<Permissible> getPermissionSubscriptions(String permission) {
        return this.permissions.getPermissionSubscriptions(permission);
    }

    @Override
    public void subscribeToDefaultPerms(boolean op, Permissible permissible) {
        this.permissions.subscribeToDefaultPerms(op, permissible);
    }

    @Override
    public void unsubscribeFromDefaultPerms(boolean op, Permissible permissible) {
        this.permissions.unsubscribeFromDefaultPerms(op, permissible);
    }

    @Override
    public Set<Permissible> getDefaultPermSubscriptions(boolean op) {
        return this.permissions.getDefaultPermSubscriptions(op);
    }

    @Override
    public Set<Permission> getPermissions() {
        return this.permissions.getPermissions();
    }

    @Override
    public void addPermissions(List<Permission> permissions) {
        this.permissions.addPermissions(permissions);
    }

    @Override
    public void clearPermissions() {
        this.permissions.clearPermissions();
    }

    @Override
    public boolean useTimings() {
        return false;
    }

    @Override
    public boolean isTransitiveDependency(PluginMeta pluginMeta, PluginMeta dependency) {
        return this.dependencies.isTransitive(pluginMeta, dependency);
    }

    @Override
    public void overridePermissionManager(Plugin plugin, @Nullable PermissionManager permissionManager) {
        throw unsupported("Overriding permission manager");
    }

    private static UnsupportedOperationException unsupported(String what) {
        return new UnsupportedOperationException(what + " is not supported by Pulp");
    }
}
