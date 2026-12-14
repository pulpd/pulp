package dev.pulpd.pulp.impl.plugin.classloading;

import java.io.Closeable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.ProtectionDomain;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookup;
import dev.pulpd.pulp.impl.plugin.classloading.packaging.PackageAttributes;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClasses;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

/**
 * Loads the classes and files of one plugin from its archive.
 *
 * <p>
 * A class is searched for in this order:
 * <ol>
 *     <li>Already loaded</li>
 *     <li>
 *         The parent class loader (only what the
 *         {@link dev.pulpd.pulp.impl.plugin.classloading.filter.FilteringClassLoader} shows)
 *     </li>
 *     <li>The plugin's own archive</li>
 *     <li>The plugin's libraries</li>
 *     <li>Other plugins through the {@link ClassLookup}</li>
 * </ol>
 *
 * @apiNote It is a {@link ConfiguredPluginClassLoader} as Paper's {@link JavaPlugin} constructor refuses
 *          any other class loader. It extends {@link URLClassLoader} as Paper's own plugin class loader
 *          does, as plugins test for it and call {@code getURLs()} to find their jar. Classes and files
 *          are still found through the archive so the URL list is only informational.
 */
public final class PluginClassLoader extends URLClassLoader implements OwnClassFinder, ConfiguredPluginClassLoader, Closeable {

    static {
        registerAsParallelCapable();
    }

    private final PluginMeta meta;
    private final PluginArchive archive;
    private final ClassLoaderSettings settings;
    private final ClassLookup lookup;
    private final LibraryClasses libraries;
    private final ProtectionDomain domain;
    private final AtomicReference<@Nullable JavaPlugin> plugin = new AtomicReference<>();
    private volatile @Nullable PackageAttributes attributes;

    /**
     * Creates a class loader for one plugin. The archive is closed with the class loader.
     *
     * @param candidate the plugin and its open archive
     * @param settings what every plugin class loader shares
     * @param lookup finds classes in other plugins
     * @param libraries finds classes in the plugin's libraries, and is closed with the class loader
     * @param domain the protection domain the plugin's classes are defined in
     */
    public PluginClassLoader(PluginCandidate candidate, ClassLoaderSettings settings, ClassLookup lookup,
                             LibraryClasses libraries, ProtectionDomain domain) {
        super(candidate.name(), urlsOf(domain), settings.parent());
        this.meta = candidate.descriptor().meta();
        this.archive = candidate.archive();
        this.settings = settings;
        this.lookup = lookup;
        this.libraries = libraries;
        this.domain = domain;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        return loadClass(name, resolve, true, true);
    }

    /**
     * Loads a class, optionally leaving out other plugins.
     *
     * @param name the binary name of the class
     * @param resolve whether to link the class
     * @param checkGlobal whether other plugins may supply the class
     * @param checkLibraries whether the plugin's libraries may supply the class
     * @return the class
     * @throws ClassNotFoundException if no allowed source has the class, or its bytes cannot be read
     */
    @Override
    public Class<?> loadClass(String name, boolean resolve, boolean checkGlobal, boolean checkLibraries)
            throws ClassNotFoundException {
        Class<?> found = findLoadedClass(name);
        if (found == null) found = fromParent(name);
        try {
            if (found == null) found = findOwn(name);
        } catch (UncheckedIOException e) {
            throw new ClassNotFoundException(name, e.getCause());
        }
        if (found == null && checkLibraries) found = this.libraries.find(name).orElse(null);
        if (found == null && checkGlobal) found = this.lookup.find(name);
        if (found == null) throw new ClassNotFoundException(name);
        if (resolve) resolveClass(found);
        return found;
    }

    @Override
    public @Nullable Class<?> findOwn(String className) {
        Class<?> loaded = findLoadedClass(className);
        if (loaded != null) return ownedOrNull(loaded);
        byte[] bytes = read(className);
        if (bytes == null) return null;
        PackageAttributes details = packageAttributes();
        synchronized (getClassLoadingLock(className)) {
            loaded = findLoadedClass(className);
            if (loaded != null) return ownedOrNull(loaded);
            byte[] transformed = this.settings.transformer().transform(className, bytes);
            definePackageOf(className, details);
            return defineClass(className, transformed, 0, transformed.length, this.domain);
        }
    }

    /**
     * Finds a class the plugin's own archive holds on the path {@code Class.forName(Module, String)} takes.
     *
     * @param name the binary name of the class
     * @return the class defined from the archive
     * @throws ClassNotFoundException if the archive has no such class, or its bytes cannot be read
     */
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        Class<?> found;
        try {
            found = findOwn(name);
        } catch (UncheckedIOException e) {
            throw new ClassNotFoundException(name, e.getCause());
        }
        if (found == null) throw new ClassNotFoundException(name);
        return found;
    }

    /**
     * Finds a file, looking in the plugin's own archive and its libraries.
     *
     * @param name the file's path inside the archive
     * @return the URL of the file, or {@code null} if neither the archive nor a library has it
     */
    @Override
    public @Nullable URL getResource(String name) {
        URL own = findResource(name);
        return own != null ? own : this.libraries.resource(name);
    }

    /**
     * Lists the files with a name in the plugin's own archive and its libraries.
     *
     * @param name the file's path inside the archive
     * @return the URLs of every file found
     * @throws IOException if a library jar cannot be read
     */
    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        List<URL> all = Collections.list(findResources(name));
        all.addAll(Collections.list(this.libraries.resources(name)));
        return Collections.enumeration(all);
    }

    @Override
    public @Nullable URL findResource(String name) {
        try {
            return this.settings.resources().locate(this.archive, name);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public Enumeration<URL> findResources(String name) {
        URL url = findResource(name);
        return Collections.enumeration(url == null ? List.of() : List.of(url));
    }

    @Override
    public PluginMeta getConfiguration() {
        return this.meta;
    }

    /**
     * Hands the loader the plugin instance it loaded and initialises that plugin. Called by
     * {@code JavaPlugin}'s constructor
     *
     * @param plugin the plugin that was just constructed
     * @throws IllegalStateException if a plugin was already handed over
     */
    @Override
    public void init(JavaPlugin plugin) {
        if (!this.plugin.compareAndSet(null, plugin)) throw new IllegalStateException("Plugin already initialized!");
        this.settings.initializer().initialize(plugin, this, this.meta, this.archive);
    }

    /**
     * Gives the group of class loader this one belongs to.
     *
     * @return always {@code null} as Pulp has no class loaded groups
     */
    @Override
    public @Nullable PluginClassLoaderGroup getGroup() {
        return null;
    }

    @Override
    public @Nullable JavaPlugin getPlugin() {
        return this.plugin.get();
    }

    /**
     * Closes the plugin's archive and libraries. Classes that are not loaded yet can no longer be
     * loaded.
     *
     * @throws IOException if the archive or libraries cannot be closed
     */
    @Override
    public void close() throws IOException {
        IOException failure = null;
        try {
            this.archive.close();
        } catch (IOException e) {
            failure = e;
        } finally {
            try {
                try {
                    this.libraries.close();
                } catch (IOException e) {
                    failure = merged(failure, e);
                }
            } finally {
                try {
                    super.close();
                } catch (IOException e) {
                    failure = merged(failure, e);
                }
            }
        }
        if (failure != null) throw failure;
    }

    private static IOException merged(@Nullable IOException first, IOException next) {
        if (first == null) return next;
        first.addSuppressed(next);
        return first;
    }

    private static URL[] urlsOf(ProtectionDomain domain) {
        URL location = domain.getCodeSource() == null ? null : domain.getCodeSource().getLocation();
        return location == null ? new URL[0] : new URL[] {location};
    }

    private @Nullable Class<?> ownedOrNull(Class<?> loaded) {
        return loaded.getClassLoader() == this ? loaded : null;
    }

    private @Nullable Class<?> fromParent(String name) {
        return this.settings.parentClasses().find(name).orElse(null);
    }

    private byte @Nullable [] read(String className) {
        try {
            return this.archive.read(className.replace('.', '/') + ".class");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void definePackageOf(String className, PackageAttributes details) {
        int dot = className.lastIndexOf('.');
        if (dot < 0) return;
        String name = className.substring(0, dot);
        if (getDefinedPackage(name) != null) return;
        try {
            definePackage(name, details.specificationTitle(), details.specificationVersion(),
                    details.specificationVendor(), details.implementationTitle(), details.implementationVersion(),
                    details.implementationVendor(), null);
        } catch (IllegalArgumentException alreadyDefined) {
            // another thread defined the package first, which is fine
        }
    }

    private PackageAttributes packageAttributes() {
        PackageAttributes details = this.attributes;
        if (details != null) return details;
        try {
            details = this.settings.packages().read(this.archive);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        this.attributes = details;
        return details;
    }

    @Override
    public String toString() {
        return "PluginClassLoader{" + getName() + "}";
    }
}
