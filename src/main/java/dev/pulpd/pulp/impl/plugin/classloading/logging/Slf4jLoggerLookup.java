package dev.pulpd.pulp.impl.plugin.classloading.logging;

import org.slf4j.Logger;

/**
 * Finds the SLF4J logger a plugin's log records are sent to.
 */
@FunctionalInterface
public interface Slf4jLoggerLookup {

    /**
     * Finds the logger for a plugin.
     *
     * @param pluginName the plugin's name
     * @return the SLF4J logger named after the plugin
     */
    Logger find(String pluginName);
}
