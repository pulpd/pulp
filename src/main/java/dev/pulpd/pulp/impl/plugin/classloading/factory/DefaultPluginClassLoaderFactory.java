package dev.pulpd.pulp.impl.plugin.classloading.factory;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.domain.LocationProtectionDomainFactory;
import dev.pulpd.pulp.impl.plugin.classloading.domain.ProtectionDomainFactory;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookupFactory;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClasses;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClassesFactory;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Creates a plugin's class loader from the settings every plugin shares. It does not register the loader.
 */
public final class DefaultPluginClassLoaderFactory implements PluginClassLoaderFactory {

    private final ClassLoaderSettings settings;
    private final ClassLookupFactory lookups;
    private final LibraryClassesFactory libraries;
    private final ProtectionDomainFactory domains;
    private final PluginClassLoaderConstructor constructor;

    /**
     * Creates a factory that gives each plugin a code source pointing at its jar.
     *
     * @param settings what every plugin class loader shares
     * @param lookups creates each plugin's lookup into other plugins
     * @param libraries downloads and loads each plugin's libraries
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public DefaultPluginClassLoaderFactory(ClassLoaderSettings settings, ClassLookupFactory lookups,
                                           LibraryClassesFactory libraries) {
        this(settings, lookups, libraries, new LocationProtectionDomainFactory(), PluginClassLoader::new);
    }

    /**
     * Creates a factory with every dependency injected.
     *
     * @param settings what every plugin class loader shares
     * @param lookups creates each plugin's lookup into other plugins
     * @param libraries downloads and loads each plugin's libraries
     * @param domains creates each plugin's protection domain
     * @param constructor constructs the class loader
     */
    DefaultPluginClassLoaderFactory(ClassLoaderSettings settings, ClassLookupFactory lookups,
                                    LibraryClassesFactory libraries, ProtectionDomainFactory domains,
                                    PluginClassLoaderConstructor constructor) {
        this.settings = settings;
        this.lookups = lookups;
        this.libraries = libraries;
        this.domains = domains;
        this.constructor = constructor;
    }

    @Override
    public PluginClassLoader create(PluginCandidate candidate) {
        LibraryClasses libraries = this.libraries.create(candidate.descriptor().meta());
        try {
            return this.constructor.create(candidate, this.settings, this.lookups.create(candidate.descriptor()),
                    libraries, this.domains.create(candidate.archive()));
        } catch (Throwable t) {
            closeAfterFailure(libraries, t);
            throw t;
        }
    }

    private static void closeAfterFailure(LibraryClasses libraries, Throwable failure) {
        try {
            libraries.close();
        } catch (Throwable t) {
            failure.addSuppressed(t);
        }
    }
}
