package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Logger;

/**
 * Creates the {@code java.util.logging} logger a plugin gets from {@code getLogger()}.
 */
@FunctionalInterface
public interface PluginLoggerFactory {

    /**
     * Creates a logger for one plugin.
     *
     * @param pluginName the plugin's name
     * @return the plugin's logger
     */
    Logger create(String pluginName);
}
