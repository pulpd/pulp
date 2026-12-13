package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * A {@code java.util.logging} logger that hands everything to an SLF4J logger, so Bukkit plugins log through
 * the server's logging setup.
 *
 * <p>Handlers added to this logger are never called.
 *
 * <p>Levels map as:
 * <ul>
 *     <li>{@code SEVERE} to error</li>
 *     <li>{@code WARNING} to warn</li>
 *     <li>{@code INFO} and {@code CONFIG} to info</li>
 *     <li>{@code FINE} to debug</li>
 *     <li>{@code FINER} and {@code FINEST} to trace</li>
 *     <li>{@code Level.OFF} never logs</li>
 * </ul>
 *
 * @apiNote Whether a message is logger is decided by SLF4J, not by the level set on this logger.
 */
public final class Slf4jBackedLogger extends Logger {

    private final org.slf4j.Logger target;
    private final Formatter formatter;

    /**
     * Creates a logger that forwards to an SLF4J logger.
     *
     * @param name the logger's name
     * @param target the SLF4J logger that receives every message
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public Slf4jBackedLogger(String name, org.slf4j.Logger target) {
        this(name, target, new SimpleFormatter());
    }

    /**
     * Creates a logger with every dependency injected.
     *
     * @param name the logger's name
     * @param target the SLF4J logger that receives every message
     * @param formatter fills in a record's message parameters
     */
    Slf4jBackedLogger(String name, org.slf4j.Logger target, Formatter formatter) {
        super(name, null);
        this.target = target;
        this.formatter = formatter;
    }

    @Override
    public boolean isLoggable(Level level) {
        if (level == Level.OFF) return false;
        int value = level.intValue();
        if (value >= Level.SEVERE.intValue()) return this.target.isErrorEnabled();
        if (value >= Level.WARNING.intValue()) return this.target.isWarnEnabled();
        if (value >= Level.CONFIG.intValue()) return this.target.isInfoEnabled();
        if (value >= Level.FINE.intValue()) return this.target.isDebugEnabled();
        return this.target.isTraceEnabled();
    }

    // maybe use the fluent api here instead?
    @Override
    public void log(LogRecord record) {
        if (!isLoggable(record.getLevel())) return;
        String message = this.formatter.formatMessage(record);
        Throwable thrown = record.getThrown();
        int value = record.getLevel().intValue();
        if (value >= Level.SEVERE.intValue()) this.target.error(message, thrown);
        else if (value >= Level.WARNING.intValue()) this.target.warn(message, thrown);
        else if (value >= Level.CONFIG.intValue()) this.target.info(message, thrown);
        else if (value >= Level.FINE.intValue()) this.target.debug(message, thrown);
        else this.target.trace(message, thrown);
    }
}
