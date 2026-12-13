package dev.pulpd.pulp.impl.plugin.classloading.factory;

import java.io.IOException;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.DescriptorOpenLoaderPolicy;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OpenLoaderPolicy;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Adds every class loader another factory creates to the {@link LoaderRegistry}
 *
 * @apiNote Nothing removes a loader from the registry here. The lifecycle step calls
 *          {@link LoaderRegistry#unregister(String)} when it disables a plugin, then closes the
 *          loader.
 */
public final class RegisteringPluginClassLoaderFactory implements PluginClassLoaderFactory {

    private final PluginClassLoaderFactory delegate;
    private final LoaderRegistry registry;
    private final OpenLoaderPolicy openPolicy;
    private final NameKey keys;

    /**
     * Creates a factory that opens each plugin as its descriptor says.
     *
     * @param delegate creates the class loaders
     * @param registry where each new class loader is registered
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public RegisteringPluginClassLoaderFactory(PluginClassLoaderFactory delegate, LoaderRegistry registry) {
        this(delegate, registry, new DescriptorOpenLoaderPolicy(), new LowerCaseNameKey());
    }

    /**
     * Creates a factory with every dependency injected
     * @param delegate creates the class loaders
     * @param registry where each new class loader is registered
     * @param openPolicy decided which plugins every plugin may see
     * @param keys turns plugin names into registry keys
     */
    RegisteringPluginClassLoaderFactory(PluginClassLoaderFactory delegate, LoaderRegistry registry,
                                        OpenLoaderPolicy openPolicy, NameKey keys) {
        this.delegate = delegate;
        this.registry = registry;
        this.openPolicy = openPolicy;
        this.keys = keys;
    }

    /**
     * Creates a class loader and registers it.
     *
     * @param candidate the plugin and its open archive
     * @return the registered class loader
     * @throws IllegalStateException if a plugin with the same name is registered; the new loader
     *                               is closed first.
     */
    @Override
    public PluginClassLoader create(PluginCandidate candidate) {
        PluginClassLoader loader = this.delegate.create(candidate);
        Descriptor descriptor = candidate.descriptor();
        try {
            this.registry.register(this.keys.of(descriptor.name()), loader, this.openPolicy.isOpen(descriptor));
        } catch (IllegalStateException e) {
            closeQuietly(loader, e);
            throw e;
        }
        return loader;
    }

    private static void closeQuietly(PluginClassLoader loader, IllegalStateException cause) {
        try {
            loader.close();
        } catch (IOException e) {
            cause.addSuppressed(e);
        }
    }
}
