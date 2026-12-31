package dev.pulpd.pulp.impl.plugin.classloading.factory;

import java.security.ProtectionDomain;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookup;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClasses;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Constructs a {@link PluginClassLoader}.
 */
@FunctionalInterface
public interface PluginClassLoaderConstructor {

    /**
     * Constructs one class loader.
     *
     * @param candidate the plugin and its open archive
     * @param settings what every plugin class loader shares
     * @param lookup finds classes in other plugins
     * @param libraries finds classes in the plugin's libraries
     * @param domain the protection domain the plugin's classes are defined in
     * @return the new class loader
     */
    PluginClassLoader create(PluginCandidate candidate, ClassLoaderSettings settings, ClassLookup lookup,
                             LibraryClasses libraries, ProtectionDomain domain);
}
