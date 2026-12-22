package dev.pulpd.pulp.impl.permission;

import dev.pulpd.pulp.impl.permission.defaults.DefaultPermissionSets;
import dev.pulpd.pulp.impl.permission.subscription.WeakSubscriptions;
import io.papermc.paper.plugin.PermissionManager;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores the permissions plugins define and who follows them.
 *
 * <p>Names are case-insensitive. Defining a name twice throws. Followers are told to recalculate
 * when the default permissions change.
 */
public final class MapPermissionManager implements PermissionManager {

    private final Map<String, Permission> permissions = new ConcurrentHashMap<>();
    private final DefaultPermissionSets defaults;
    private final WeakSubscriptions<String> byPermission;
    private final WeakSubscriptions<Boolean> byDefault;

    /**
     * Creates an empty manager.
     *
     * @param defaults the sets of default permissions
     * @param byPermission followers of single permissions, by lower case name
     * @param byDefault followers of the default permissions, by op flag
     */
    public MapPermissionManager(DefaultPermissionSets defaults, WeakSubscriptions<String> byPermission,
                                WeakSubscriptions<Boolean> byDefault) {
        this.defaults = defaults;
        this.byPermission = byPermission;
        this.byDefault = byDefault;
    }

    @Override
    public @Nullable Permission getPermission(String name) {
        return this.permissions.get(key(name));
    }

    @Override
    public void addPermission(Permission permission) {
        define(permission);
        recalculateFollowers();
    }

    @Override
    public void addPermissions(List<Permission> permissions) {
        permissions.forEach(this::define);
        recalculateFollowers();
    }

    @Override
    public void removePermission(Permission permission) {
        this.permissions.remove(key(permission.getName()));
    }

    @Override
    public void removePermission(String name) {
        this.permissions.remove(key(name));
    }

    @Override
    public Set<Permission> getDefaultPermissions(boolean op) {
        return this.defaults.get(op);
    }

    @Override
    public void recalculatePermissionDefaults(Permission permission) {
        // we use a null check like paper as plugins seem to pass null into this?
        if (permission == null || !this.permissions.containsKey(key(permission.getName()))) return;
        this.defaults.remove(permission);
        this.defaults.add(permission);
        recalculateFollowers();
    }

    @Override
    public void subscribeToPermission(String permission, Permissible permissible) {
        this.byPermission.subscribe(key(permission), permissible);
    }

    @Override
    public void unsubscribeFromPermission(String permission, Permissible permissible) {
        this.byPermission.unsubscribe(key(permission), permissible);
    }

    @Override
    public Set<Permissible> getPermissionSubscriptions(String permission) {
        return this.byPermission.snapshot(key(permission));
    }

    @Override
    public void subscribeToDefaultPerms(boolean op, Permissible permissible) {
        this.byDefault.subscribe(op, permissible);
    }

    @Override
    public void unsubscribeFromDefaultPerms(boolean op, Permissible permissible) {
        this.byDefault.unsubscribe(op, permissible);
    }

    @Override
    public Set<Permissible> getDefaultPermSubscriptions(boolean op) {
        return this.byDefault.snapshot(op);
    }

    @Override
    public Set<Permission> getPermissions() {
        return Set.copyOf(this.permissions.values());
    }

    @Override
    public void clearPermissions() {
        this.permissions.clear();
        this.defaults.clear();
    }

    private void define(Permission permission) {
        String name = key(permission.getName());
        if (this.permissions.putIfAbsent(name, permission) != null)
            throw new IllegalArgumentException("The permission " + name + " is already defined");
        this.defaults.add(permission);
    }

    private void recalculateFollowers() {
        this.byDefault.snapshot(true).forEach(Permissible::recalculatePermissions);
        this.byDefault.snapshot(false).forEach(Permissible::recalculatePermissions);
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
