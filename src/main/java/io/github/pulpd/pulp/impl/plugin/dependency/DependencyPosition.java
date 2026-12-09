package io.github.pulpd.pulp.impl.plugin.dependency;

/**
 * Places a dependency in load order relative to the plugin that declares it.
 */
public enum DependencyPosition {

    /**
     * The dependency loads first.
     */
    BEFORE,

    /**
     * The dependency loads afterward.
     */
    AFTER,

    /**
     * The order between the two is left open.
     */
    UNSPECIFIED
}
