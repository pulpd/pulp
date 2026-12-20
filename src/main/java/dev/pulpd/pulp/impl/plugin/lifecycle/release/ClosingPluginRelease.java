package dev.pulpd.pulp.impl.plugin.lifecycle.release;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.slf4j.Logger;

import java.io.IOException;

/**
 * Unregisters a plugin's class loader and closes it, which also closes its jar and libraries.
 */
public final class ClosingPluginRelease implements PluginRelease {

    private final LoaderRegistry registry;
    private final Logger logger;
    private final NameKey keys;

    /**
     * Creates a release that registers names in lower case.
     *
     * @param registry where class loaders are registered
     * @param logger where a failure to close is logged
     */
    @UnitTestIgnored(reason = "only wires default dependencies")
    public ClosingPluginRelease(LoaderRegistry registry, Logger logger) {
        this(registry, logger, new LowerCaseNameKey());
    }

    /**
     * Creates a release with every dependency injected.
     *
     * @param registry where class loaders are registered
     * @param logger where a failure to close is logged
     * @param keys turns plugin names into registry keys
     */
    ClosingPluginRelease(LoaderRegistry registry, Logger logger, NameKey keys) {
        this.registry = registry;
        this.logger = logger;
        this.keys = keys;
    }

    @Override
    public void release(PluginClassLoader loader) {
        String name = loader.getConfiguration().getName();
        this.registry.unregister(this.keys.of(name));
        try {
            loader.close();
        } catch (IOException e) {
            this.logger.warn("Could not close the class loader of {}", name, e);
        }
    }
}
