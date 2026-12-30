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
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClasses;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClassesFactory;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import dev.pulpd.pulp.loader.api.classloading.spi.ClassTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultPluginClassLoaderFactoryTest {

    @Mock
    private ParentClasses parentClasses;

    @Mock
    private ClassTransformer transformer;

    @Mock
    private ResourceLocator resources;

    @Mock
    private PackageAttributesReader packages;

    @Mock
    private PluginInitializer initializer;

    @Mock
    private ClassLookupFactory lookups;

    @Mock
    private ClassLookup lookup;

    @Mock
    private LibraryClassesFactory libraryFactory;

    @Mock
    private LibraryClasses libraries;

    @Mock
    private ProtectionDomainFactory domains;

    private final ProtectionDomain domain = new ProtectionDomain(null, null);

    @Mock
    private PluginClassLoaderConstructor constructor;

    @Mock
    private PluginClassLoader loader;

    private PluginCandidate candidate;

    private ClassLoaderSettings settings;

    private DefaultPluginClassLoaderFactory factory;

    @BeforeEach
    void setUp() {
        this.candidate = PluginCandidates.candidate();
        this.settings = new ClassLoaderSettings(null, this.parentClasses, this.transformer,
                this.resources, this.packages, this.initializer);
        this.factory = new DefaultPluginClassLoaderFactory(this.settings, this.lookups,
                this.libraryFactory, this.domains, this.constructor);
    }

    @Test
    void constructsTheLoaderWithTheSettingsLookupLibrariesAndDomainOfThePlugin() {
        when(this.lookups.create(this.candidate.descriptor())).thenReturn(this.lookup);
        when(this.libraryFactory.create(this.candidate.descriptor().meta())).thenReturn(this.libraries);
        when(this.domains.create(this.candidate.archive())).thenReturn(this.domain);
        when(this.constructor.create(this.candidate, this.settings, this.lookup, this.libraries, this.domain))
                .thenReturn(this.loader);

        PluginClassLoader created = this.factory.create(this.candidate);

        assertSame(this.loader, created);
    }

    @Test
    void closesTheLibrariesWhenTheLoaderCannotBeConstructed() throws Exception {
        IllegalStateException failure = new IllegalStateException("no lookup");
        when(this.libraryFactory.create(this.candidate.descriptor().meta())).thenReturn(this.libraries);
        when(this.lookups.create(this.candidate.descriptor())).thenThrow(failure);
        doThrow(new IOException("locked")).when(this.libraries).close();

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        assertEquals("locked", thrown.getSuppressed()[0].getMessage());
        verify(this.libraries).close();
    }

    @Test
    void closesTheLibrariesWhenAnErrorIsThrown() throws Exception {
        StackOverflowError failure = new StackOverflowError();
        when(this.libraryFactory.create(this.candidate.descriptor().meta())).thenReturn(this.libraries);
        when(this.lookups.create(this.candidate.descriptor())).thenThrow(failure);

        StackOverflowError thrown = assertThrows(StackOverflowError.class, () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        verify(this.libraries).close();
    }

    @Test
    void keepsTheOriginalFailureWhenClosingTheLibrariesThrowsAnUncheckedException() throws Exception {
        IllegalStateException failure = new IllegalStateException("no lookup");
        IllegalArgumentException closeFailure = new IllegalArgumentException("bad close");
        when(this.libraryFactory.create(this.candidate.descriptor().meta())).thenReturn(this.libraries);
        when(this.lookups.create(this.candidate.descriptor())).thenThrow(failure);
        doThrow(closeFailure).when(this.libraries).close();

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.factory.create(this.candidate));

        assertSame(failure, thrown);
        assertSame(closeFailure, thrown.getSuppressed()[0]);
    }
}
