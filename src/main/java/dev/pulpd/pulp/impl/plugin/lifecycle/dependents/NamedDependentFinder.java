package dev.pulpd.pulp.impl.plugin.lifecycle.dependents;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;

import java.util.*;

/**
 * Finds the plugins that depend on a plugin that is going away (plugins that require it, and
 * enabled plugins that name it or that it declared it loads before).
 *
 * <p>A dependency declared with {@link DependencyPosition#AFTER} ({@code loadbefore} in
 * {@code plugin.yml}) means the named plugin loads after the plugin that declares it so it makes
 * the named plugin a dependent of the declaring plugin and not the other way round.
 */
public final class NamedDependentFinder implements DependentFinder {

    private final NameKey keys;

    /**
     * Creates a finder that compares names in lower case.
     */
    public NamedDependentFinder() {
        this(new LowerCaseNameKey());
    }

    /**
     * Creates a finder with every dependency injected.
     *
     * @param keys turns plugin names into comparable keys
     */
    NamedDependentFinder(NameKey keys) {
        this.keys = keys;
    }

    @Override
    public Set<String> find(PluginCandidate gone, Collection<PluginCandidate> loaded,
                            Collection<PluginCandidate> enabled) {
        Map<String, PluginCandidate> byKey = new HashMap<>();
        loaded.forEach(candidate -> byKey.put(this.keys.of(candidate.name()), candidate));
        byKey.put(this.keys.of(gone.name()), gone);
        Set<String> enabledKeys = new HashSet<>();
        enabled.forEach(candidate -> enabledKeys.add(this.keys.of(candidate.name())));
        Set<String> goneKeys = new HashSet<>();
        goneKeys.add(this.keys.of(gone.name()));
        Set<String> found = new LinkedHashSet<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (PluginCandidate candidate : loaded) {
                String key = this.keys.of(candidate.name());
                if (goneKeys.contains(key) || !goes(candidate, goneKeys, enabledKeys.contains(key), byKey)) continue;
                goneKeys.add(key);
                found.add(candidate.name());
                changed = true;
            }
        }
        return found;
    }

    /**
     * Checks whether a plugin has to go because other plugins are going.
     *
     * @param candidate the plugin to check
     * @param goneKeys the plugins already going
     * @param enabled whether the candidate is enabled
     * @param byKey every candidate by key
     * @return true if it must go too
     */
    private boolean goes(PluginCandidate candidate, Set<String> goneKeys, boolean enabled,
                         Map<String, PluginCandidate> byKey) {
        for (Dependency dependency : candidate.descriptor().dependencies())
            if (dependency.position() != DependencyPosition.AFTER && goneKeys.contains(this.keys.of(dependency.name()))
                    && (enabled || dependency.required())) return true;
        return enabled && loadsAfterGone(candidate, goneKeys, byKey);
    }

    /**
     * Checks whether a plugin that is going asked for this plugin to load after it.
     *
     * @param candidate the plugin to check
     * @param goneKeys the plugins going
     * @param byKey every candidate by key
     * @return true if one did
     */
    private boolean loadsAfterGone(PluginCandidate candidate, Set<String> goneKeys,
                                   Map<String, PluginCandidate> byKey) {
        String key = this.keys.of(candidate.name());
        for (String goneKey : goneKeys)
            for (Dependency dependency : byKey.get(goneKey).descriptor().dependencies())
                if (dependency.position() == DependencyPosition.AFTER && this.keys.of(dependency.name()).equals(key))
                    return true;
        return false;
    }
}
