package dev.pulpd.pulp.impl.plugin.declaration;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Tells which plugins a plugin reaches through the dependencies it joins, directly or through
 * other plugins.
 *
 * <p>A plugin that is declared reaches itself. A cycle is walked once. Any thread may call it.
 */
public final class DependencyReach {

    private final PluginDeclarations declarations;

    /**
     * Creates a reach over the declarations.
     *
     * @param declarations what each plugin declares
     */
    public DependencyReach(PluginDeclarations declarations) {
        this.declarations = declarations;
    }

    /**
     * Checks whether one plugin reaches another.
     *
     * @param key the name key of the plugin that looks
     * @param otherKey the name key of the plugin looked for
     * @return whether it is reached; false when the looking plugin is not declared
     */
    public boolean reaches(String key, String otherKey) {
        DeclarationSnapshot snapshot = this.declarations.snapshot();
        if (!snapshot.byKey().containsKey(key)) return false;
        return walk(snapshot, key).contains(otherKey);
    }

    private Set<String> walk(DeclarationSnapshot snapshot, String start) {
        Set<String> seen = new HashSet<>();
        Deque<String> pending = new ArrayDeque<>();
        pending.add(start);
        String key;
        while ((key = pending.poll()) != null) {
            if (!seen.add(key)) continue;
            Declaration declaration = snapshot.byKey().get(key);
            if (declaration != null) pending.addAll(declaration.joined());
        }
        return seen;
    }
}
