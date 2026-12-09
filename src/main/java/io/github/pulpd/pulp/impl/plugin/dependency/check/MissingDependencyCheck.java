package io.github.pulpd.pulp.impl.plugin.dependency.check;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import io.github.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import io.github.pulpd.pulp.impl.plugin.key.NameKey;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import io.github.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Finds the plugins whose required dependencies are absent
 */
public final class MissingDependencyCheck {

    private final NameKey keys;

    /**
     * Creates the check with lowercase name keys.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public MissingDependencyCheck() {
        this(new LowerCaseNameKey());
    }

    /**
     * Creates the check with every dependency injected.
     *
     * @param keys turns plugin names into comparable keys
     */
    MissingDependencyCheck(NameKey keys) {
        this.keys = keys;
    }

    /**
     * Finds every plugin that cannot load because a required dependency is missing, directly or transitively.
     *
     * @param candidates every plugin found
     * @return one failure per plugin that cannot load in the order they were found
     */
    public List<LoadFailure> find(Collection<PluginCandidate> candidates) {
        Set<String> present = new HashSet<>();
        candidates.forEach(c -> present.add(key(c.name())));
        List<LoadFailure> failures = new ArrayList<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (PluginCandidate candidate : candidates) {
                if (!present.contains(key(candidate.name()))) continue;
                for (Dependency dependency : candidate.descriptor().dependencies()) {
                    if (dependency.required() && !present.contains(key(dependency.name()))) {
                        present.remove(key(candidate.name()));
                        failures.add(new LoadFailure(candidate.name(), "missing required dependency " + dependency.name()));
                        changed = true;
                        break;
                    }
                }
            }
        }
        return failures;
    }

    private String key(String name) {
        return this.keys.of(name);
    }
}
