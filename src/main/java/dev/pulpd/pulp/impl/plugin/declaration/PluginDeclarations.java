package dev.pulpd.pulp.impl.plugin.declaration;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Records what every plugin accepted for loading declares, until it is cleared. Disabling a plugin
 * does not remove its declaration.
 *
 * <p>Any thread may call every method.
 */
public final class PluginDeclarations {

    private final NameKey keys;
    private final Object writeLock = new Object();
    private volatile DeclarationSnapshot snapshot = new DeclarationSnapshot(Map.of());

    /**
     * Creates an empty record that tells plugins apart by their name in lower case.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public PluginDeclarations() {
        this(new LowerCaseNameKey());
    }

    /**
     * Creates an empty record with every dependency injected.
     *
     * @param keys turns plugins names into comparable keys
     */
    PluginDeclarations(NameKey keys) {
        this.keys = keys;
    }

    /**
     * Records plugins. A plugin replaces an earlier one with the same name.
     *
     * @param candidates the plugins
     */
    public void declare(Collection<PluginCandidate> candidates) {
        synchronized (this.writeLock) {
            Map<String, Declaration> next = new HashMap<>(this.snapshot.byKey());
            for (PluginCandidate candidate : candidates) {
                Declaration declaration = declarationOf(candidate);
                next.put(declaration.key(), declaration);
            }
            this.snapshot = new DeclarationSnapshot(next);
        }
    }

    /**
     * Returns the declarations as they are now. A later change gives a new object and leaves this
     * one as it is.
     *
     * @return the declarations
     */
    public DeclarationSnapshot snapshot() {
        return this.snapshot;
    }

    /**
     * Forgets every plugin.
     */
    public void clear() {
        synchronized (this.writeLock) {
            this.snapshot = new DeclarationSnapshot(Map.of());
        }
    }

    private Declaration declarationOf(PluginCandidate candidate) {
        List<String> joined = candidate.descriptor().dependencies().stream()
                .filter(Dependency::joinClasspath)
                .map(dependency -> this.keys.of(dependency.name()))
                .toList();
        return new Declaration(this.keys.of(candidate.name()), joined);
    }
}
