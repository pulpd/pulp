package dev.pulpd.pulp.impl.plugin.classloading.factory;

import java.io.IOException;
import java.security.ProtectionDomain;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.domain.ProtectionDomainFactory;
import dev.pulpd.pulp.impl.plugin.classloading.init.PluginInitializer;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookup;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookupFactory;
import dev.pulpd.pulp.impl.plugin.classloading.packaging.PackageAttributesReader;
import dev.pulpd.pulp.impl.plugin.classloading.parent.ParentClasses;
import dev.pulpd.pulp.impl.plugin.classloading.resource.ResourceLocator;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OpenLoaderPolicy;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import dev.pulpd.pulp.loader.api.classloading.spi.ClassTransformer;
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
    private PluginClassLoaderFactory delegate;

    @Mock
    private PluginClassLoader loader;

    @Mock
    private OpenLoaderPolicy openPolicy;

    @Mock
    private LoaderRegistry registry;

    private final PluginCandidate candidate = PluginCandidates.candidate("Shop");

    private RegisteringPluginClassLoaderFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new RegisteringPluginClassLoaderFactory(this.delegate, this.registry, this.openPolicy,
                NameKeys.lowerCase());
        when(this.delegate.create(this.candidate)).thenReturn(this.loader);
        when(this.openPolicy.isOpen(this.candidate.descriptor())).thenReturn(true);
    }

    @Test
    void registersTheCreatedLoaderUnderTheNameKeyAndTheOpenSetting() {
        assertSame(this.loader, this.factory.create(this.candidate));
        verify(this.registry).register("shop", this.loader, true);
    }

    @Test
    void closesTheLoaderWhenThePluginIsAlreadyRegistered() throws Exception {
        IllegalStateException duplicate = new IllegalStateException("duplicate");
        doThrow(duplicate).when(this.registry).register("shop", this.loader, true);

        assertSame(duplicate, assertThrows(IllegalStateException.class, () -> this.factory.create(this.candidate)));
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
