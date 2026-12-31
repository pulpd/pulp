package dev.pulpd.pulp.impl.plugin.classloading.logging;

import java.util.logging.Logger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Slf4jPluginLoggerFactoryTest {

    @Mock
    private Slf4jLoggerLookup targets;

    @Mock
    private PluginLoggerConstructor loggers;

    @Mock
    private org.slf4j.Logger target;

    private final Logger logger = Logger.getAnonymousLogger();

    private Slf4jPluginLoggerFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new Slf4jPluginLoggerFactory(this.targets, this.loggers);
    }

    @Test
    void createsTheLoggerFromThePluginNameAndItsSlf4jLogger() {
        when(this.targets.find("Shop")).thenReturn(this.target);
        when(this.loggers.create("Shop", this.target)).thenReturn(this.logger);

        Logger created = this.factory.create("Shop");

        assertSame(this.logger, created);
    }
}
