package dev.pulpd.pulp.impl.plugin.classloading.settings;

import dev.pulpd.pulp.impl.plugin.classloading.init.PluginInitializer;
import dev.pulpd.pulp.impl.plugin.classloading.packaging.PackageAttributesReader;
import dev.pulpd.pulp.impl.plugin.classloading.parent.ParentClasses;
import dev.pulpd.pulp.impl.plugin.classloading.resource.ResourceLocator;
import dev.pulpd.pulp.loader.api.classloading.spi.ClassTransformer;

/**
 * Holds what every plugin class loader shares.
 *
 * @param parent the class loader plugins use as their parent, normally a {@code FilteringClassLoader}
 * @param parentClasses looks up the classes plugins take from the parent
 * @param transformer rewrites each plugin class before it is defined
 * @param resources turns files in a plugin archive into URLs
 * @param packages reads the package details of a plugin archive
 * @param initializer gives a constructed plugin its server, data folder, file and logger
 */
public record ClassLoaderSettings(ClassLoader parent, ParentClasses parentClasses, ClassTransformer transformer,
                                  ResourceLocator resources, PackageAttributesReader packages,
                                  PluginInitializer initializer) {
}
