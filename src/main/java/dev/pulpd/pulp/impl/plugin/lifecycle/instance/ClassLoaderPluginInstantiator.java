package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Loads a plugin's main class through the plugin's own class loader.
 */
public final class ClassLoaderPluginInstantiator implements PluginInstantiator {

    private static final String FORBIDDEN_PACKAGE = "org.bukkit";

    private final PluginConstructor constructor;

    /**
     * Creates an instantiator that constructs plugins by reflection.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public ClassLoaderPluginInstantiator() {
        this(new ReflectivePluginConstructor());
    }

    /**
     * Creates an instantiator with its dependency injected.
     *
     * @param constructor calls the main class's constructor
     */
    ClassLoaderPluginInstantiator(PluginConstructor constructor) {
        this.constructor = constructor;
    }

    @Override
    public JavaPlugin instantiate(PluginClassLoader loader) throws InvalidPluginException {
        String main = loader.getConfiguration().getMainClass();
        if (main.startsWith(FORBIDDEN_PACKAGE + "."))
            throw new InvalidPluginException("The main class " + main + " cannot be in the " + FORBIDDEN_PACKAGE + " package");
        return this.constructor.construct(typeOf(loader, main));
    }

    private Class<? extends JavaPlugin> typeOf(PluginClassLoader loader, String main) throws InvalidPluginException {
        try {
            return loader.loadClass(main).asSubclass(JavaPlugin.class);
        } catch (ClassNotFoundException | LinkageError e) {
            throw new InvalidPluginException("Cannot find the main class '" + main + "'", e);
        } catch (ClassCastException e) {
            throw new InvalidPluginException("The main class '" + main + "' must extend JavaPlugin", e);
        }
    }
}
