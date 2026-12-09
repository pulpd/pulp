package io.github.pulpd.pulp.impl.plugin.dependency;

/**
 * Describes one other plugin that a plugin names in its descriptor.
 *
 * @param name the other plugin's name, compared ignoring case
 * @param required whether the declaring plugin fails to load without it
 * @param position where the other plugin loads relative to the declaring one
 * @param joinClasspath whether the declaring plugin may load the other plugin's classes
 */
public record Dependency(String name, boolean required, DependencyPosition position, boolean joinClasspath) {
}
