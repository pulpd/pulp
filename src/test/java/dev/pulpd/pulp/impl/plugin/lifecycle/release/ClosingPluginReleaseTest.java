package dev.pulpd.pulp.impl.plugin.lifecycle.release;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClosingPluginReleaseTest {

    @Mock
    private LoaderRegistry registry;

    @Mock
    private Logger logger;

    @Mock
    private PluginClassLoader loader;

    @Mock
    private PluginMeta meta;

    private ClosingPluginRelease release;

    @BeforeEach
    void setUp() {
        this.release = new ClosingPluginRelease(this.registry, this.logger, NameKeys.lowerCase());
        when(this.loader.getConfiguration()).thenReturn(this.meta);
        when(this.meta.getName()).thenReturn("Shop");
    }

    @Test
    void unregistersTheLoaderAndThenClosesIt() throws Exception {
        this.release.release(this.loader);

        InOrder order = inOrder(this.registry, this.loader);
        order.verify(this.registry).unregister("shop");
        order.verify(this.loader).close();
    }

    @Test
    void logsALoaderThatCannotBeClosed() throws Exception {
        IOException stuck = new IOException("stuck");
        doThrow(stuck).when(this.loader).close();

        this.release.release(this.loader);

        verify(this.logger).warn("Could not close the class loader of {}", "Shop", stuck);
    }
}
