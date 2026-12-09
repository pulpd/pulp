package io.github.pulpd.pulp.impl.plugin.descriptor;

/**
 * Identifies the descriptor format a plugin was declared with.
 */
public enum DescriptorKind {
    /**
     * Declared in {@code plugin.yml} with Bukkit's rules.
     */
    LEGACY,

    /**
     * Declared in {@code paper-plugin.yml} with Paper's rules.
     */
    PAPER
}
