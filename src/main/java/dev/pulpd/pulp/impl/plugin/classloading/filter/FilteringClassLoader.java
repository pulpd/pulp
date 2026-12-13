package dev.pulpd.pulp.impl.plugin.classloading.filter;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.jetbrains.annotations.Nullable;

/**
 * Shows plugins only the parts of the mod and class loader they may use.<br>
 * This is the parent of every plugin class loader.
 *
 * <p>A class or file the {@link ParentClassFilter} denies is reported as not found.
 *
 * @apiNote Resource paths are turned into names with slashes as dots, so {@code dev/pulpd/pulp/impl/X.class} is
 *          judged in the same way as {@code dev.pulpd.pulp.impl.X.class} by the same prefix rules as classes.
 */
public final class FilteringClassLoader extends ClassLoader {

    static {
        registerAsParallelCapable();
    }

    private final ParentClassFilter filter;

    /**
     * Creates a loader with Pulp's rules
     *
     * @param loader the parent class loader
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public FilteringClassLoader(ClassLoader loader) {
        this(loader, new PulpClassFilter());
    }

    /**
     * Creates a loader with every dependency injected
     *
     * @param loader the parent class loader
     * @param filter decides which classes and files plugins may see
     */
    FilteringClassLoader(ClassLoader loader, ParentClassFilter filter) {
        super("pulp-plugin-parent", loader);
        this.filter = filter;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (!this.filter.allows(name)) throw new ClassNotFoundException(name);
        return super.loadClass(name, resolve);
    }

    @Override
    public @Nullable URL getResource(String name) {
        return allows(name) ? super.getResource(name) : null;
    }

    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        return allows(name) ? super.getResources(name) : Collections.emptyEnumeration();
    }

    private boolean allows(String resourcePath) {
        return this.filter.allows(resourcePath.replace('/', '.'));
    }
}
