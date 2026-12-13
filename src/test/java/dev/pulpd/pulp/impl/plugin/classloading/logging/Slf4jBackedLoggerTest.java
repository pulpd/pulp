package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Level;
import java.util.logging.SimpleFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Slf4jBackedLoggerTest {

    @Mock
    private Logger target;

    private Slf4jBackedLogger logger;

    @BeforeEach
    void setUp() {
        this.logger = new Slf4jBackedLogger("Shop", this.target, new SimpleFormatter());
    }

    @Test
    void keepsItsName() {
        assertEquals("Shop", this.logger.getName());
    }

    @Test
    void sendsSevereToError() {
        when(this.target.isErrorEnabled()).thenReturn(true);

        this.logger.log(Level.SEVERE, "bad");

        verify(this.target).error("bad", (Throwable) null);

    }

    @Test
    void sendsWarningToWarnWithTheThrowable() {
        RuntimeException failure = new RuntimeException("x");
        when(this.target.isWarnEnabled()).thenReturn(true);

        this.logger.log(Level.WARNING, "careful", failure);

        verify(this.target).warn("careful", failure);
    }

    @Test
    void sendsInfoAndConfigToInfo() {
        when(this.target.isInfoEnabled()).thenReturn(true);

        this.logger.info("hello");
        this.logger.config("setting");

        verify(this.target).info("hello", (Throwable) null);
        verify(this.target).info("setting", (Throwable) null);
    }

    @Test
    void sendsFineToDebug() {
        when(this.target.isDebugEnabled()).thenReturn(true);

        this.logger.fine("detail");

        verify(this.target).debug("detail", (Throwable) null);
    }

    @Test
    void sendsFinerAndFinestToTrace() {
        when(this.target.isTraceEnabled()).thenReturn(true);

        this.logger.finer("more");
        this.logger.finest("most");

        verify(this.target).trace("more", (Throwable) null);
        verify(this.target).trace("most", (Throwable) null);
    }

    @Test
    void fillsInMessageParameters() {
        when(this.target.isInfoEnabled()).thenReturn(true);

        this.logger.log(Level.INFO, "Loaded {0} of {1}", new Object[]{2, 5});

        verify(this.target).info("Loaded 2 of 5", (Throwable) null);
    }

    @Test
    void dropsAMessageTheTargetDoesNotWant() {
        when(this.target.isInfoEnabled()).thenReturn(false);

        this.logger.info("quiet");

        verify(this.target).isInfoEnabled();
        verifyNoMoreInteractions(this.target);
    }

    @Test
    void neverLogsAtLevelOff() {
        assertFalse(this.logger.isLoggable(Level.OFF));
        verifyNoInteractions(this.target);
    }

    @Test
    void asksTheTargetWhetherALevelIsLoggable() {
        when(this.target.isDebugEnabled()).thenReturn(true);
        when(this.target.isTraceEnabled()).thenReturn(false);

        assertTrue(this.logger.isLoggable(Level.FINE));
        assertFalse(this.logger.isLoggable(Level.FINEST));
    }
}
