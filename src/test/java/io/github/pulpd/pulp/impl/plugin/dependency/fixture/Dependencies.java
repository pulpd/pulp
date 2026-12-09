package io.github.pulpd.pulp.impl.plugin.dependency.fixture;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;

/**
 * Builds mocked dependencies.
 */
public final class Dependencies {

    private Dependencies() {}

    /**
     * Creates a dependency that does not join the classpath.
     *
     * @param name the other plugin's name
     * @param required whether it is required
     * @param position where it loads
     * @return the mocked dependency
     */
    public static Dependency dependency(String name, boolean required, DependencyPosition position) {
        return new Dependency(name, required, position, false);
    }
}
