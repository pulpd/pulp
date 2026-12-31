package dev.pulpd.pulp.impl.plugin.classloading.filter;

/**
 * Decides which classes a plugin's class loader may see from its parent class loader.
 */
@FunctionalInterface
public interface ParentClassFilter {

    /**
     * Checks whether a class may be loaded from the parent class loader.
     *
     * @param className the binary name of the class, such as {@code com.example.MyPlugin}
     * @return {@code true} if the parent may supply the class, else {@code false} if the plugin must
     *         find it elsewhere.
     */
    boolean allows(String className);
}
