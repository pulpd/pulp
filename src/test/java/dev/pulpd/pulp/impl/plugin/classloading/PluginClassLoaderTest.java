package dev.pulpd.pulp.impl.plugin.classloading;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSigner;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.Collections;
import java.util.Enumeration;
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
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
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

    private Descriptor descriptor;

    private byte[] bytes;

    private PluginClassLoader loader;

    @BeforeEach
    void setUp() throws IOException {
        this.bytes = ClassBytes.of(SampleClass.class);
        this.descriptor = Descriptors.descriptor("Shop");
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

        Class<?> loaded = this.loader.loadClass(NAME);

        assertSame(this.loader, loaded.getClassLoader());
    }

    @Test
    void definesTheClassInTheProtectionDomainOfThePlugin() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        Class<?> loaded = this.loader.loadClass(NAME);

        assertSame(this.domain, loaded.getProtectionDomain());
    }

    @Test
    void definesThePackageWithTheManifestDetails() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        Class<?> loaded = this.loader.loadClass(NAME);

        assertEquals("1.2", loaded.getPackage().getImplementationVersion());
    }

    @Test
    void readsTheManifestOnceForAllClassesOfAPackage() throws Exception {
        String other = OtherSampleClass.class.getName();
        parentServesObject();
        when(this.parentClasses.find(other)).thenReturn(Optional.empty());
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

        Class<?> loaded = this.loader.loadClass("java.lang.String");

        assertSame(String.class, loaded);
        verifyNoInteractions(this.archive, this.lookup);
    }

    @Test
    void usesItsOwnClassWhenTheParentDoesNotHaveIt() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        Class<?> loaded = this.loader.loadClass(NAME);

        assertSame(this.loader, loaded.getClassLoader());
    }

    @Test
    void asksOtherPluginsLastAndDoesNotDefineTheirClass() throws Exception {
        when(this.parentClasses.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.libraries.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.archive.read("com/other/Api.class")).thenReturn(null);
        when(this.lookup.find("com.other.Api")).thenAnswer(_ -> Integer.class);

        Class<?> loaded = this.loader.loadClass("com.other.Api");

        assertSame(Integer.class, loaded);
    }

    @Test
    void leavesOutOtherPluginsWhenToldNotToCheckGlobal() throws Exception {
        when(this.parentClasses.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.libraries.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.archive.read("com/other/Api.class")).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("com.other.Api", false, false, true));

        verifyNoInteractions(this.lookup);
    }

    @Test
    void throwsWhenNoOneHasTheClass() throws Exception {
        when(this.parentClasses.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.libraries.find("com.other.Api")).thenReturn(Optional.empty());
        when(this.archive.read("com/other/Api.class")).thenReturn(null);
        when(this.lookup.find("com.other.Api")).thenReturn(null);

        assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass("com.other.Api"));
    }

    @Test
    void readsAClassOnlyOnce() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);

        Class<?> first = this.loader.loadClass(NAME);

        Class<?> second = this.loader.loadClass(NAME);

        assertSame(first, second);
        verify(this.archive, times(1)).read(ENTRY);
    }

    @Test
    void reportsAnUnreadableClassAsNotFoundWithTheCause() throws Exception {
        when(this.parentClasses.find(NAME)).thenReturn(Optional.empty());
        IOException failure = new IOException("bad jar");
        when(this.archive.read(ENTRY)).thenThrow(failure);

        ClassNotFoundException thrown = assertThrows(ClassNotFoundException.class, () -> this.loader.loadClass(NAME));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void findOwnNeverAsksTheParentOrOtherPlugins() throws Exception {
        when(this.archive.read("com/other/Api.class")).thenReturn(null);

        Class<?> found = this.loader.findOwn("com.other.Api");

        assertNull(found);
        verifyNoInteractions(this.parentClasses, this.lookup);
    }

    @Test
    void findOwnReturnsAClassThisLoaderAlreadyDefined() throws Exception {
        parentServesObject();
        packageDetails("1.2");
        archiveHolds(SampleClass.class, this.bytes);
        Class<?> defined = this.loader.loadClass(NAME);

        Class<?> found = this.loader.findOwn(NAME);

        assertSame(defined, found);
    }

    @Test
    void findOwnDoesNotHandOutAClassItOnlyBorrowedFromTheParent() throws Exception {
        when(this.parentClasses.find("java.lang.String")).thenReturn(Optional.of(String.class));
        when(this.archive.read("java/lang/String.class")).thenReturn(null);
        this.loader.loadClass("java.lang.String");

        Class<?> own = this.loader.findOwn("java.lang.String");

        assertNull(own);
    }

    @Test
    void findsAFileThroughTheLocator() throws Exception {
        URL url = URI.create("jar:file:///srv/shop.jar!/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(url);

        URL found = this.loader.getResource("config.yml");

        assertSame(url, found);
    }

    @Test
    void findsNoFileWhenTheLocatorFails() throws Exception {
        when(this.resources.locate(this.archive, "config.yml")).thenThrow(new IOException("closed"));
        when(this.libraries.resource("config.yml")).thenReturn(null);

        URL found = this.loader.getResource("config.yml");

        assertNull(found);
    }

    @Test
    void listsTheFileTheLocatorFindsAsTheOnlyResource() throws Exception {
        URL url = URI.create("jar:file:///srv/shop.jar!/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(url);

        Enumeration<URL> found = this.loader.findResources("config.yml");

        assertEquals(url, found.nextElement());
    }

    @Test
    void listsNoResourceWhenTheLocatorFindsNone() throws Exception {
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);

        Enumeration<URL> found = this.loader.findResources("config.yml");

        assertFalse(found.hasMoreElements());
    }

    @Test
    void exposesThePluginMetadata() {
        PluginMeta configuration = this.loader.getConfiguration();

        assertSame(this.descriptor.meta(), configuration);
    }

    @Test
    void hasNoPluginBeforeItIsInitialised() {
        JavaPlugin plugin = this.loader.getPlugin();

        assertNull(plugin);
    }

    @Test
    void remembersThePluginItIsInitialisedWith() {
        this.loader.init(this.plugin);

        JavaPlugin found = this.loader.getPlugin();

        assertSame(this.plugin, found);
    }

    @Test
    void initialisesThePluginThroughTheInitializer() {
        this.loader.init(this.plugin);

        verify(this.initializer).initialize(this.plugin, this.loader, this.descriptor.meta(), this.archive);
    }

    @Test
    void hasNoClassLoaderGroup() {
        PluginClassLoaderGroup group = this.loader.getGroup();

        assertNull(group);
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
        String name = this.loader.toString();

        assertEquals("PluginClassLoader{Shop}", name);
    }

    @Test
    void listsTheJarAsItsOnlyUrlWhenTheJarHasALocation() throws Exception {
        URL jar = URI.create("file:///srv/plugins/shop.jar").toURL();
        ProtectionDomain located = new ProtectionDomain(new CodeSource(jar, (CodeSigner[]) null), null);
        ClassLoaderSettings settings = new ClassLoaderSettings(null, this.parentClasses, this.transformer,
                this.resources, this.packages, this.initializer);

        try (PluginClassLoader withJar = new PluginClassLoader(new PluginCandidate(this.archive, this.descriptor),
                settings, this.lookup, this.libraries, located)) {
            URL[] urls = withJar.getURLs();

            assertArrayEquals(new URL[] {jar}, urls);
        }
    }

    @Test
    void listsNoUrlWhenTheJarHasNoLocation() {
        URL[] urls = this.loader.getURLs();

        assertEquals(0, urls.length);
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

        Class<?> found = this.loader.findClass(NAME);

        assertSame(this.loader, found.getClassLoader());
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
        PluginClassLoader child = withParent(new ServingClassLoader(fromParent));

        URL found = child.getResource("config.yml");

        assertSame(own, found);
    }

    @Test
    void getResourceIgnoresTheParentWhenTheArchiveLacksTheFile() throws Exception {
        URL fromParent = URI.create("file:///parent/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);
        when(this.libraries.resource("config.yml")).thenReturn(null);
        PluginClassLoader child = withParent(new ServingClassLoader(fromParent));

        URL found = child.getResource("config.yml");

        assertNull(found);
    }

    @Test
    void getResourcesLeavesOutTheParentFile() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        URL fromParent = URI.create("file:///parent/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);
        when(this.libraries.resources("config.yml")).thenReturn(Collections.emptyEnumeration());
        PluginClassLoader child = withParent(new ServingClassLoader(fromParent));

        Enumeration<URL> found = child.getResources("config.yml");

        assertEquals(List.of(own), Collections.list(found));
    }

    @Test
    void getResourceFallsBackToTheLibrariesWhenTheArchiveLacksTheFile() throws Exception {
        URL fromLibrary = URI.create("file:///lib/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(null);
        when(this.libraries.resource("config.yml")).thenReturn(fromLibrary);

        URL found = this.loader.getResource("config.yml");

        assertSame(fromLibrary, found);
    }

    @Test
    void getResourceDoesNotAskTheLibrariesWhenTheArchiveHasTheFile() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);

        URL found = this.loader.getResource("config.yml");

        assertSame(own, found);
        verifyNoInteractions(this.libraries);
    }

    @Test
    void getResourcesListsTheArchiveFileBeforeTheLibraryFiles() throws Exception {
        URL own = URI.create("file:///own/config.yml").toURL();
        URL fromLibrary = URI.create("file:///lib/config.yml").toURL();
        when(this.resources.locate(this.archive, "config.yml")).thenReturn(own);
        when(this.libraries.resources("config.yml")).thenReturn(Collections.enumeration(List.of(fromLibrary)));

        Enumeration<URL> found = this.loader.getResources("config.yml");

        assertEquals(List.of(own, fromLibrary), Collections.list(found));
    }

    @Test
    void asksTheLibrariesAfterItsOwnJarAndBeforeOtherPlugins() throws Exception {
        when(this.parentClasses.find("com.lib.Util")).thenReturn(Optional.empty());
        when(this.archive.read("com/lib/Util.class")).thenReturn(null);
        when(this.libraries.find("com.lib.Util")).thenReturn(Optional.of(String.class));

        Class<?> loaded = this.loader.loadClass("com.lib.Util");

        assertSame(String.class, loaded);
        verifyNoInteractions(this.lookup);
    }

    @Test
    void skipsTheLibrariesWhenToldNotToCheckThem() throws Exception {
        when(this.parentClasses.find("com.lib.Util")).thenReturn(Optional.empty());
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

        Class<?> loaded = this.loader.loadClass(NAME);

        assertSame(this.loader, loaded.getClassLoader());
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

        IOException thrown = assertThrows(IOException.class, () -> this.loader.close());

        assertSame(failure, thrown);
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
