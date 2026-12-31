package dev.pulpd.pulp.impl.plugin.descriptor;

/**
 * Identifies the descriptor format a plugin was declared with.
 */
public enum DescriptorKind {
    /**
     * Declared in {@code plugin.yml}.
     */
    LEGACY,

    /**
     * Declared in {@code paper-plugin.yml}.
     */
    PAPER
}
