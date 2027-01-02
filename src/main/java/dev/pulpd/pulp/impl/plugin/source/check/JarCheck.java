package dev.pulpd.pulp.impl.plugin.source.check;

import java.nio.file.Path;

/**
 * Tells whether a path is a jar file.
 */
@FunctionalInterface
public interface JarCheck {

    /**
     * Tells whether a path is a jar file.
     *
     * @param file the path to check
     * @return whether it is a jar file
     */
    boolean isJar(Path file);
}
