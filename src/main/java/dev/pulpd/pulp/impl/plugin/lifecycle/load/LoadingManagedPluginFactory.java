package dev.pulpd.pulp.impl.plugin.lifecycle.load;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.factory.PluginClassLoaderFactory;
import dev.pulpd.pulp.impl.plugin.lifecycle.call.PluginCall;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.PluginInstantiator;
import dev.pulpd.pulp.impl.plugin.lifecycle.release.PluginRelease;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Creates a plugin's class loader, builds its plugin object and runs {@code onLoad}. A failure
 * after the class loader exists releases it before the failure is rethrown.
 */
public final class LoadingManagedPluginFactory implements ManagedPluginFactory {

    private final PluginClassLoaderFactory loaders;
    private final PluginInstantiator instantiator;
    private final PluginCall loadCall;
    private final PluginRelease release;

    /**
     * Creates a factory.
     *
     * @param loaders creates every plugin's class loader
     * @param instantiator builds each plugin object
     * @param loadCall runs {@code onLoad}
     * @param release closes a class loader when loading fails
     */
    public LoadingManagedPluginFactory(PluginClassLoaderFactory loaders, PluginInstantiator instantiator,
                                       PluginCall loadCall, PluginRelease release) {
        this.loaders = loaders;
        this.instantiator = instantiator;
        this.loadCall = loadCall;
        this.release = release;
    }

    @Override
    public ManagedPlugin create(PluginCandidate candidate) throws InvalidPluginException {
        PluginClassLoader loader = this.loaders.create(candidate);
        try {
            JavaPlugin plugin = this.instantiator.instantiate(loader);
            this.loadCall.run(plugin);
            return new ManagedPlugin(candidate, loader, plugin);
        } catch (Throwable t) {
            this.release.release(loader);
            throw t;
        }
    }
}
