package dev.pulpd.pulp.impl.plugin.classloading;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSigner;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import dev.pulpd.pulp.impl.plugin.classloading.filter.fixture.ServingClassLoader;
import dev.pulpd.pulp.impl.plugin.classloading.fixture.ClassBytes;
import dev.pulpd.pulp.impl.plugin.classloading.fixture.OtherSampleClass;
import dev.pulpd.pulp.impl.plugin.classloading.fixture.SampleClass;
import dev.pulpd.pulp.impl.plugin.classloading.init.PluginInitializer;
import dev.pulpd.pulp.impl.plugin.classloading.lookup.ClassLookup;
import dev.pulpd.pulp.impl.plugin.classloading.packaging.PackageAttributes;
import dev.pulpd.pulp.impl.plugin.classloading.packaging.PackageAttributesReader;
import dev.pulpd.pulp.impl.plugin.classloading.parent.ParentClasses;
import dev.pulpd.pulp.impl.plugin.classloading.resource.ResourceLocator;
import dev.pulpd.pulp.impl.plugin.classloading.settings.ClassLoaderSettings;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.library.loader.LibraryClasses;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.loader.api.classloading.spi.ClassTransformer;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PluginClassLoaderTest {

    private static final String NAME = SampleClass.class.getName();
    private static final String ENTRY = ClassBytes.entryName(SampleClass.class);

    @Mock
    private ParentClasses parentClasses;

    @Mock
    private PluginArchive archive;

    @Mock
    private ClassTransformer transformer;

    @Mock
    private ClassLookup lookup;

    @Mock
    private ResourceLocator resources;

    @Mock
    private PackageAttributesReader packages;

    @Mock
    private PluginInitializer initializer;

    private final ProtectionDomain domain = new ProtectionDomain(null, null);

    @Mock
    private LibraryClasses libraries;

    @Mock
    private JavaPlugin plugin;

    private final Descriptor descriptor = Descriptors.descriptor("Shop");

    private byte[] bytes;

    private PluginClassLoader loader;

    @BeforeEach
    void setUp() throws IOException {
        this.bytes = ClassBytes.of(SampleClass.class);
        ClassLoaderSettings settings = new ClassLoaderSettings(null, this.parentClasses, this.transformer,
                this.resources, this.packages, this.initializer);
        this.loader = new PluginClassLoader(new PluginCandidate(this.archive, this.descriptor), settings, this.lookup,
                this.libraries, this.domain);
    }

    private void parentServesObject() {
        when(this.parentClasses.find("java.lang.Object")).thenReturn(Optional.of(Object.class));
        when(this.parentClasses.find(NAME)).thenReturn(Optional.empty());
    }

    private void archiveHolds(Class<?> type, byte[] content) throws IOException {
        when(this.archive.read(ClassBytes.entryName(type))).thenReturn(content);
        when(this.transformer.transform(type.getName(), content)).thenReturn(content);
    }

    private void packageDetails(String version) throws IOException {
        when(this.packages.read(this.archive)).thenReturn(new PackageAttributes(null,
                null, null, null, version, null));
    }

    @Test
    void definesAClassFromTheArchiveAfterTransformingIt() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        Class<?> loaded = this.loader.loadClass(NAME);

        assertSame(this.loader, loaded.getClassLoader());
        assertEquals(NAME, loaded.getName());
        verifyNoInteractions(this.lookup);
    }

    @Test
    void definesTheBytesTheTransformerReturns() throws Exception {
        byte[] original = new byte[]{1, 2, 3};
        parentServesObject();
        packageDetails("1.2");
        when(this.archive.read(ENTRY)).thenReturn(original);
        when(this.transformer.transform(NAME, original)).thenReturn(this.bytes);

        assertSame(this.loader, this.loader.loadClass(NAME).getClassLoader());
    }

    @Test
    void definesTheClassInTheProtectionDomainOfThePlugin() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertSame(this.domain, this.loader.loadClass(NAME).getProtectionDomain());
    }

    @Test
    void definesThePackageWithTheManifestDetails() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertEquals("1.2", this.loader.loadClass(NAME).getPackage().getImplementationVersion());
    }

    @Test
    void readsTheManifestOnceForAllClassesOfAPackage() throws Exception {
        String other = OtherSampleClass.class.getName();
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);
        archiveHolds(OtherSampleClass.class, ClassBytes.of(OtherSampleClass.class));

        this.loader.loadClass(NAME);
        this.loader.loadClass(other);

        verify(this.packages, times(1)).read(this.archive);
    }

    @Test
    void prefersTheParentWhenTheFilterAllowsIt() throws Exception {
        when(this.parentClasses.find("java.lang.String")).thenReturn(Optional.of(String.class));

        assertSame(String.class, this.loader.loadClass("java.lang.String"));
        verifyNoInteractions(this.archive, this.lookup);
    }

    @Test
    void usesItsOwnClassWhenTheParentDoesNotHaveIt() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertSame(this.loader, this.loader.loadClass(NAME).getClassLoader());
    }

    @Test
    void asksOtherPluginsLastAndDoesNotDefineTheirClass() throws Exception {
        when(this.archive.read("com/other/Api.class")).thenReturn(null);
        when(this.lookup.find("com.other.Api")).thenAnswer(_ -> Integer.class);

        assertSame(Integer.class, this.loader.loadClass("com.other.Api"));
    }

    @Test
    void leavesOutOtherPluginsWhenToldNotToCheckGlobal() throws Exception {
        when(this.archive.read("com/other/Api.class")).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("com.other.Api", false, false, true));
        verifyNoInteractions(this.lookup);
    }

    @Test
    void throwsWhenNoOneHasTheClass() throws Exception {
        when(this.archive.read("com/other/Api.class")).thenReturn(null);
        when(this.lookup.find("com.other.Api")).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("com.other.Api"));
    }

    @Test
    void readsAClassOnlyOnce() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertSame(this.loader.loadClass(NAME), this.loader.loadClass(NAME));
        verify(this.archive, times(1)).read(ENTRY);
    }

    @Test
    void reportsAnUnreadableClassAsNotFoundWithTheCause() throws Exception {
        IOException failure = new IOException("bad jar");
        when(this.archive.read(ENTRY)).thenThrow(failure);

        ClassNotFoundException thrown = assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass(NAME));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void findOwnNeverAsksTheParentOrOtherPlugins() throws Exception {
        when(this.archive.read("com/other/Api.class")).thenReturn(null);

        assertNull(this.loader.findOwn("com.other.Api"));
        verifyNoInteractions(this.parentClasses, this.lookup);
    }

    @Test
    void findOwnReturnsAClassThisLoaderAlreadyDefined() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);
        Class<?> defined = this.loader.loadClass(NAME);

        assertSame(defined, this.loader.findOwn(NAME));
    }

    @Test
    void findOwnDoesNotHandOutAClassItOnlyBorrowedFromTheParent() throws Exception {
        when(this.parentClasses.find("java.lang.String")).thenReturn(Optional.of(String.class));
        this.loader.loadClass("java.lang.String");

        assertNull(this.loader.findOwn("java.lang.String"));
    }

    @Test
    void findsAFileThroughTheLocator() throws Exception {
        URL url = URI.create("jar:file:///srv/shop.jar!/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(url);

        assertSame(url, this.loader.getResource("config.yml"));
    }

    @Test
    void findsNoFileWhenTheLocatorFails() throws Exception {
        when(this.resources.locate(this.archive, "config.yml")).thenThrow(new IOException("closed"));

        assertNull(this.loader.getResource("config.yml"));
    }

    @Test
    void listsTheFileTheLocatorFindsAsTheOnlyResource() throws Exception {
        URL url = URI.create("jar:file:///srv/shop.jar!/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(url);

        assertEquals(url, this.loader.findResources("config.yml").nextElement());
    }

    @Test
    void listsNoResourceWhenTheLocatorFindsNone() throws Exception {
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);

        assertFalse(this.loader.findResources("config.yml").hasMoreElements());
    }

    @Test
    void exposesThePluginMetadata() {
        assertSame(this.descriptor.meta(), this.loader.getConfiguration());
    }

    @Test
    void remembersThePluginItIsInitialisedWith() {
        assertNull(this.loader.getPlugin());

        this.loader.init(this.plugin);

        assertSame(this.plugin, this.loader.getPlugin());
    }

    @Test
    void initialisesThePluginThroughTheInitializer() {
        this.loader.init(this.plugin);

        verify(this.initializer).initialize(this.plugin, this.loader, this.descriptor.meta(), this.archive);
    }

    @Test
    void hasNoClassLoaderGroup() {
        assertNull(this.loader.getGroup());
    }

    @Test
    void refusesASecondPlugin() {
        this.loader.init(this.plugin);

        assertThrows(IllegalStateException.class, () -> this.loader.init(this.plugin));
    }

    @Test
    void closesItsArchive() throws Exception {
        this.loader.close();

        verify(this.archive).close();
    }

    @Test
    void namesItselfAfterThePlugin() {
        assertEquals("PluginClassLoader{Shop}", this.loader.toString());
    }

    @Test
    void listsTheJarAsItsOnlyUrlWhenTheJarHasALocation() throws Exception {
        URL jar = URI.create("file:///srv/plugins/shop.jar").toURL();
        ProtectionDomain located = new ProtectionDomain(new CodeSource(jar, (CodeSigner[]) null), null);
        ClassLoaderSettings settings = new ClassLoaderSettings(null, this.parentClasses, this.transformer,
                this.resources, this.packages, this.initializer);

        try (PluginClassLoader withJar = new PluginClassLoader(new PluginCandidate(this.archive, this.descriptor),
                settings, this.lookup, this.libraries, located)) {
            assertArrayEquals(new URL[] {jar}, withJar.getURLs());
        }
    }

    @Test
    void listsNoUrlWhenTheJarHasNoLocation() {
        assertEquals(0, this.loader.getURLs().length);
    }

    @Test
    void isAUrlClassLoaderBecausePluginsTestForIt() {
        assertInstanceOf(URLClassLoader.class, this.loader);
    }

    @Test
    void findClassDefinesAClassFromTheArchive() throws Exception {
        when(this.parentClasses.find("java.lang.Object")).thenReturn(Optional.<Class<?>>of(Object.class));
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertSame(this.loader, this.loader.findClass(NAME).getClassLoader());
    }

    @Test
    void findClassThrowsWhenTheArchiveLacksTheClass() throws Exception {
        when(this.archive.read(ENTRY)).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.findClass(NAME));
    }

    @Test
    void findClassReportsAnUnreadableClassAsNotFoundWithTheCause() throws Exception {
        IOException failure = new IOException("bad jar");
        when(this.archive.read(ENTRY)).thenThrow(failure);

        ClassNotFoundException thrown = assertThrows(ClassNotFoundException.class, () -> this.loader.findClass(NAME));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void getResourcePrefersTheFileInTheArchiveOverTheParent() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        URL fromParent = URI.create("file:///parent/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);

        assertSame(own, withParent(new ServingClassLoader(fromParent)).getResource("config.yml"));
    }

    @Test
    void getResourceIgnoresTheParentWhenTheArchiveLacksTheFile() throws Exception {
        URL fromParent = URI.create("file:///parent/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);

        assertNull(withParent(new ServingClassLoader(fromParent)).getResource("config.yml"));
    }

    @Test
    void getResourcesLeavesOutTheParentFile() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        URL fromParent = URI.create("file:///parent/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);
        when(this.libraries.resources("config.yml")).thenReturn(Collections.emptyEnumeration());

        List<URL> all = Collections.list(withParent(new ServingClassLoader(fromParent)).getResources("config.yml"));

        assertEquals(List.of(own), all);
    }

    @Test
    void getResourceFallsBackToTheLibrariesWhenTheArchiveLacksTheFile() throws Exception {
        URL fromLibrary = URI.create("file:///lib/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);
        when(this.libraries.resource("config.yml")).thenReturn(fromLibrary);

        assertSame(fromLibrary, this.loader.getResource("config.yml"));
    }

    @Test
    void getResourceDoesNotAskTheLibrariesWhenTheArchiveHasTheFile() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);

        assertSame(own, this.loader.getResource("config.yml"));
        verifyNoInteractions(this.libraries);
    }

    @Test
    void getResourcesListsTheArchiveFileBeforeTheLibraryFiles() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        URL fromLibrary = URI.create("file:///lib/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);
        when(this.libraries.resources("config.yml")).thenReturn(Collections.enumeration(List.of(fromLibrary)));

        assertEquals(List.of(own, fromLibrary), Collections.list(this.loader.getResources("config.yml")));
    }

    @Test
    void asksTheLibrariesAfterItsOwnJarAndBeforeOtherPlugins() throws Exception {
        when(this.archive.read("com/lib/Util.class")).thenReturn(null);
        when(this.libraries.find("com.lib.Util")).thenReturn(Optional.of(String.class));

        assertSame(String.class, this.loader.loadClass("com.lib.Util"));
        verifyNoInteractions(this.lookup);
    }

    @Test
    void skipsTheLibrariesWhenToldNotToCheckThem() throws Exception {
        when(this.archive.read("com/lib/Util.class")).thenReturn(null);
        when(this.lookup.find("com.lib.Util")).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("com.lib.Util", false, true, false));
        verifyNoInteractions(this.libraries);
    }

    @Test
    void prefersItsOwnClassOverTheLibraries() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        assertSame(this.loader, this.loader.loadClass(NAME).getClassLoader());
        verifyNoInteractions(this.libraries);
    }

    @Test
    void closesItsLibrariesWithTheArchive() throws Exception {
        this.loader.close();

        verify(this.libraries).close();
    }

    @Test
    void closesItsLibrariesEvenWhenTheArchiveCannotBeClosed() throws Exception {
        IOException failure = new IOException("locked");
        doThrow(failure).when(this.archive).close();

        assertSame(failure, assertThrows(IOException.class, () -> this.loader.close()));
        verify(this.libraries).close();
    }

    @Test
    void throwsTheFirstCloseFailureAndKeepsTheOthersAsSuppressed() throws Exception {
        IOException first = new IOException("archive");
        IOException second = new IOException("libraries");
        doThrow(first).when(this.archive).close();
        doThrow(second).when(this.libraries).close();

        IOException thrown = assertThrows(IOException.class, () -> this.loader.close());

        assertSame(first, thrown);
        assertSame(second, thrown.getSuppressed()[0]);
    }

    private PluginClassLoader withParent(ClassLoader parent) {
        ClassLoaderSettings settings = new ClassLoaderSettings(parent, this.parentClasses, this.transformer,
                this.resources, this.packages, this.initializer);
        return new PluginClassLoader(new PluginCandidate(this.archive, this.descriptor), settings, this.lookup,
                this.libraries, this.domain);
    }
}
