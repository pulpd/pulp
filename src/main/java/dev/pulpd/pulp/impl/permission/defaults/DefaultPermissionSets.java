package dev.pulpd.pulp.impl.permission.defaults;

import org.bukkit.permissions.Permission;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the permissions that a player gets by default, one set for operators and one for everyone
 * else.
 */
public final class DefaultPermissionSets {

    private final Set<Permission> operators = ConcurrentHashMap.newKeySet();
    private final Set<Permission> others = ConcurrentHashMap.newKeySet();

    /**
     * Creates empty default sets.
     */
    public DefaultPermissionSets() {}

    /**
     * Files a permission under the sets its {@code default} value grants it to.
     *
     * @param permission the permission to file
     */
    public void add(Permission permission) {
        switch (permission.getDefault()) {
            case TRUE -> {
                this.operators.add(permission);
                this.others.add(permission);
            }
            case OP -> this.operators.add(permission);
            case NOT_OP -> this.others.add(permission);
            case FALSE -> {}
        }
    }

    /**
     * Removes a permission from both sets.
     *
     * @param permission the permission to remove
     */
    public void remove(Permission permission) {
        this.operators.remove(permission);
        this.others.remove(permission);
    }

    /**
     * Empties both sets.
     */
    public void clear() {
        this.operators.clear();
        this.others.clear();
    }

    /**
     * Copies one of the sets.
     *
     * @param op true for the operators' set, false for everyone else's
     * @return an unmodifiable snapshot
     */
    public Set<Permission> get(boolean op) {
        return Set.copyOf(op ? this.operators : this.others);
    }
}
