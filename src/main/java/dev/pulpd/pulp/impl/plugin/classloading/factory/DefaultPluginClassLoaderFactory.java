package dev.pulpd.pulp.impl.plugin.classloading.factory;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.domain.LocationProtectionDomainFactory;
import dev.pulpd.pulp.impl.plugin.classloading.domain.ProtectionDomainFactory;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookupFactory;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Creates a plugin's class loader from the settings every plugin shares. It does not register the loader.
 */
public final class DefaultPluginClassLoaderFactory implements PluginClassLoaderFactory {

    private final ClassLoaderSettings settings;
    private final ClassLookupFactory lookups;
    private final ProtectionDomainFactory domains;
    private final PluginClassLoaderConstructor constructor;

    /**
     * Creates a factory that gives each plugin a code source pointing at its jar.
     *
     * @param settings what each plugin class loader shares
     * @param lookups creates each plugin's lookup into other plugins
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public DefaultPluginClassLoaderFactory(ClassLoaderSettings settings, ClassLookupFactory lookups) {
        this(settings, lookups, new LocationProtectionDomainFactory(), PluginClassLoader::new);
    }

    /**
     * Creates a factory with every dependency injected.
     *
     * @param settings what every plugin class loader shares
     * @param lookups creates each plugin's lookup into other plugins
     * @param domains creates each plugin's protection domain
     * @param constructor constructs the class loader
     */
    DefaultPluginClassLoaderFactory(ClassLoaderSettings settings, ClassLookupFactory lookups,
                                           ProtectionDomainFactory domains, PluginClassLoaderConstructor constructor) {
        this.settings = settings;
        this.lookups = lookups;
        this.domains = domains;
        this.constructor = constructor;
    }

    @Override
    public PluginClassLoader create(PluginCandidate candidate) {
        return this.constructor.create(candidate, this.settings, this.lookups.create(candidate.descriptor()),
                this.domains.create(candidate.archive()));
    }
}
