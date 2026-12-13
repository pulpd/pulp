package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import org.jspecify.annotations.Nullable;

/**
 * Finds a class in other plugins when a plugin's own jar and its parent do not have it.
 */
@FunctionalInterface
public interface ClassLookup {

    /**
     * Looks for a class in the plugins this lookup may see.
     *
     * @param className the binary name of the class
     * @return the class, or {@code null} if none of those plugins have it
     */
    @Nullable Class<?> find(String className);
}
