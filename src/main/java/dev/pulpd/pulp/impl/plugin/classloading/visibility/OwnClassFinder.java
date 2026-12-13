package dev.pulpd.pulp.impl.plugin.classloading.visibility;

import org.jspecify.annotations.Nullable;

/**
 * Finds a class among the ones a plugin ships so that other plugins can use it.
 */
@FunctionalInterface
public interface OwnClassFinder {

    /**
     * Finds a class in this plugin's own jar and defines it if it was not loaded yet.
     *
     * <p>It never asks the parent class loader or other plugins so that two plugins cannot ask each
     * other in a cycle.
     *
     * @param className the binary name of the class
     * @return the class, or {@code null} if the plugin's jar does not hold it
     * @throws java.io.UncheckedIOException if the jar holds the class but it cannot be read
     */
    @Nullable Class<?> findOwn(String className);
}
