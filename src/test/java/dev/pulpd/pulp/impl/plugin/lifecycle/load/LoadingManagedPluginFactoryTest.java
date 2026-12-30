package dev.pulpd.pulp.impl.plugin.lifecycle.load;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.factory.PluginClassLoaderFactory;
import dev.pulpd.pulp.impl.plugin.lifecycle.call.PluginCall;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.PluginInstantiator;
import dev.pulpd.pulp.impl.plugin.lifecycle.release.PluginRelease;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoadingManagedPluginFactoryTest {

    @Mock
    private PluginClassLoaderFactory loaders;

    @Mock
    private PluginInstantiator instantiator;

    @Mock
    private PluginCall loadCall;

    @Mock
    private PluginRelease release;

    @Mock
    private PluginClassLoader loader;

    @Mock
    private JavaPlugin plugin;

    private PluginCandidate candidate;

    private LoadingManagedPluginFactory factory;

    @BeforeEach
    void setUp() {
        this.candidate = PluginCandidates.candidate();
        this.factory = new LoadingManagedPluginFactory(this.loaders, this.instantiator, this.loadCall, this.release);
    }

    @Test
    void returnsTheBuiltPluginWithItsCandidateAndLoader() throws Exception {
        when(this.loaders.create(this.candidate)).thenReturn(this.loader);
        when(this.instantiator.instantiate(this.loader)).thenReturn(this.plugin);

        ManagedPlugin managed = this.factory.create(this.candidate);

        assertEquals(new ManagedPlugin(this.candidate, this.loader, this.plugin), managed);
    }

    @Test
    void runsTheLoadStepAfterBuildingThePlugin() throws Exception {
        when(this.loaders.create(this.candidate)).thenReturn(this.loader);
        when(this.instantiator.instantiate(this.loader)).thenReturn(this.plugin);

        this.factory.create(this.candidate);

        InOrder order = inOrder(this.instantiator, this.loadCall);
        order.verify(this.instantiator).instantiate(this.loader);
        order.verify(this.loadCall).run(this.plugin);
    }

    @Test
    void releasesTheLoaderWhenThePluginCannotBeBuilt() throws Exception {
        InvalidPluginException failure = new InvalidPluginException("no main class");
        when(this.loaders.create(this.candidate)).thenReturn(this.loader);
        when(this.instantiator.instantiate(this.loader)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        verify(this.release).release(this.loader);
    }

    @Test
    void releasesTheLoaderWhenTheLoadStepFails() throws Exception {
        IllegalStateException failure = new IllegalStateException("onLoad failed");
        when(this.loaders.create(this.candidate)).thenReturn(this.loader);
        when(this.instantiator.instantiate(this.loader)).thenReturn(this.plugin);
        doThrow(failure).when(this.loadCall).run(this.plugin);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        verify(this.release).release(this.loader);
    }

    @Test
    void releasesNothingWhenNoLoaderWasCreated() {
        IllegalStateException failure = new IllegalStateException("download failed");
        when(this.loaders.create(this.candidate)).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        verifyNoInteractions(this.release, this.instantiator, this.loadCall);
    }
}
