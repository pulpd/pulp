package dev.pulpd.pulp.impl.plugin.classloading.factory;

import java.io.IOException;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OpenLoaderPolicy;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisteringPluginClassLoaderFactoryTest {

    @Mock
    private NameKey keys;

    @Mock
    private PluginClassLoaderFactory delegate;

    @Mock
    private PluginClassLoader loader;

    @Mock
    private OpenLoaderPolicy openPolicy;

    @Mock
    private LoaderRegistry registry;

    private PluginCandidate candidate;

    private RegisteringPluginClassLoaderFactory factory;

    @BeforeEach
    void setUp() {
        this.candidate = PluginCandidates.candidate("Shop");
        this.factory = new RegisteringPluginClassLoaderFactory(this.delegate, this.registry, this.openPolicy,
                this.keys);
        when(this.keys.of("Shop")).thenReturn("shop");
        when(this.delegate.create(this.candidate)).thenReturn(this.loader);
        when(this.openPolicy.isOpen(this.candidate.descriptor())).thenReturn(true);
    }

    @Test
    void registersTheCreatedLoaderUnderTheNameKeyAndTheOpenSetting() {
        PluginClassLoader created = this.factory.create(this.candidate);

        assertSame(this.loader, created);
        verify(this.registry).register("shop", this.loader, true);
    }

    @Test
    void closesTheLoaderWhenThePluginIsAlreadyRegistered() throws Exception {
        IllegalStateException duplicate = new IllegalStateException("duplicate");
        doThrow(duplicate).when(this.registry).register("shop", this.loader, true);

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.factory.create(this.candidate));

        assertSame(duplicate, thrown);
        verify(this.loader).close();
    }

    @Test
    void keepsTheDuplicateErrorWhenTheLoaderCannotBeClosed() throws Exception {
        IllegalStateException duplicate = new IllegalStateException("duplicate");
        IOException stuck = new IOException("stuck");
        doThrow(duplicate).when(this.registry).register("shop", this.loader, true);
        doThrow(stuck).when(this.loader).close();

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.factory.create(this.candidate));

        assertArrayEquals(new Throwable[]{stuck}, thrown.getSuppressed());
    }
}
