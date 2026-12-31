package dev.pulpd.pulp.impl.permission.subscription;

import org.bukkit.permissions.Permissible;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Remembers which permissibles follow which key and holds them weakly.
 *
 * @param <K> the key subscribers follow, such as a permission name or an op flag
 */
public final class WeakSubscriptions<K> {

    private final Map<K, Set<Permissible>> subscribers = new ConcurrentHashMap<>();
    private final Supplier<Set<Permissible>> weakSets;

    /**
     * Creates an empty registry.
     *
     * @param weakSets makes a new empty set that holds its members weakly and is safe for
     *                 concurrent use
     */
    public WeakSubscriptions(Supplier<Set<Permissible>> weakSets) {
        this.weakSets = weakSets;
    }

    /**
     * Adds a permissible to the followers of a key.
     *
     * @param key the key to follow
     * @param permissible the follower to add
     */
    public void subscribe(K key, Permissible permissible) {
        this.subscribers.compute(key, (k, set) -> {
            Set<Permissible> followers = set == null ? this.weakSets.get() : set;
            followers.add(permissible);
            return followers;
        });
    }

    /**
     * Removes a permissible from the followers of a key and forgets the key once nobody follows
     * it.
     *
     * @param key the key to stop following
     * @param permissible the follower to remove
     */
    public void unsubscribe(K key, Permissible permissible) {
        this.subscribers.computeIfPresent(key, (k, set) -> {
            set.remove(permissible);
            return set.isEmpty() ? null : set;
        });
    }

    /**
     * Copies the current followers of a key.
     *
     * @param key the key to lookup
     * @return an unmodifiable snapshot, empty when nobody follows the key
     */
    public Set<Permissible> snapshot(K key) {
        Set<Permissible> set = this.subscribers.get(key);
        if (set == null) return Set.of();
        synchronized (set) {
            return Set.copyOf(set);
        }
    }
}
