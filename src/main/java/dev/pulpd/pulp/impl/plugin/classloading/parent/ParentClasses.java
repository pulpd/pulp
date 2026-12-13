package dev.pulpd.pulp.impl.plugin.classloading.parent;

import java.util.Optional;

/**
 * Looks up the classes a plugin class loader takes from its parent.
 */
@FunctionalInterface
public interface ParentClasses {

    /**
     * Finds a class in the parent.
     *
     * @param name the binary name of the class
     * @return the class, or empty when the parent does not have it
     */
    Optional<Class<?>> find(String name);
}
