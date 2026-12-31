package dev.pulpd.pulp.impl.plugin.classloading.parent;

import java.util.Optional;

/**
 * Looks up classes in a parent class loader.
 */
public final class LoaderParentClasses implements ParentClasses {

    private final ClassLoader parent;

    /**
     * Creates a lookup over a parent class loader.
     *
     * @param parent the class loader to ask, normally a {@code FilteringClassLoader}
     */
    public LoaderParentClasses(ClassLoader parent) {
        this.parent = parent;
    }

    /**
     * Finds a class in the parent class loader.
     *
     * @param name the binary name of the class
     * @return the class, or empty when the parent does not have it
     */
    @Override
    public Optional<Class<?>> find(String name) {
        try {
            return Optional.of(this.parent.loadClass(name));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }
}
