package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Logger;

import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.slf4j.LoggerFactory;

/**
 * Creates plugin loggers that write to the SLF4J logger of the same name as the plugin.
 */
public final class Slf4jPluginLoggerFactory implements PluginLoggerFactory {

    private final Slf4jLoggerLookup targets;
    private final PluginLoggerConstructor loggers;

    /**
     * Creates a factory that uses SLF4J's logger factory.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public Slf4jPluginLoggerFactory() {
        this(LoggerFactory::getLogger, Slf4jBackedLogger::new);
    }

    /**
     * Creates a factory with every dependency injected.
     *
     * @param targets finds the SLF4J logger for a plugin name
     * @param loggers creates the plugin logger from its name and SLF4J logger
     */
    Slf4jPluginLoggerFactory(Slf4jLoggerLookup targets, PluginLoggerConstructor loggers) {
        this.targets = targets;
        this.loggers = loggers;
    }

    @Override
    public Logger create(String pluginName) {
        return this.loggers.create(pluginName, this.targets.find(pluginName));
    }
}
