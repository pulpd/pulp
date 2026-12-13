package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Logger;

/**
 * Creates a plugin logger that forwards to SLF4J.
 */
public interface PluginLoggerConstructor {

    /**
     * Creates the logger.
     *
     * @param pluginName the plugin's name
     * @param target the SLF4J logger every record is forwarded to
     * @return a {@code java.util.logging} logger backed by the target
     */
    Logger create(String pluginName, org.slf4j.Logger target);
}
