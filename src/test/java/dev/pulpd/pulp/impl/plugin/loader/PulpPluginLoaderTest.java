package dev.pulpd.pulp.impl.plugin.loader;

import dev.pulpd.pulp.impl.event.scan.ListenerScanner;
import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.ProviderNotFoundException;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SuppressWarnings("removal")
@ExtendWith(MockitoExtension.class)
class PulpPluginLoaderTest {

    @Mock
    private Supplier<PluginManager> managers;

    @Mock
    private PluginManager manager;

    @Mock
    private Plugin plugin;

    @Mock
    private ListenerScanner scanner;

    @Mock
    private DescriptorReader reader;

    @Mock
    private ArchiveOpener archives;

    private final File file = new File("a.jar");

    private PulpPluginLoader loader;

    @BeforeEach
    void setUp() {
        this.loader = new PulpPluginLoader(this.managers, this.scanner, this.reader, this.archives);
    }

    @Test
    void isRegisteredAsTheBukkitService() {
        List<Class<? extends PluginLoader>> providers = ServiceLoader.load(PluginLoader.class).stream()
                .<Class<? extends PluginLoader>>map(ServiceLoader.Provider::type)
                .toList();

        assertEquals(List.of(PulpPluginLoader.class), providers);
    }

    @Test
    void loadsThroughThePluginManager() throws Exception {
        when(this.managers.get()).thenReturn(this.manager);
        when(this.manager.loadPlugin(this.file)).thenReturn(this.plugin);

        Plugin loaded = this.loader.loadPlugin(this.file);

        assertSame(this.plugin, loaded);
    }

    @Test
    void rejectsAFileThatGivesNoPlugin() throws Exception {
        when(this.managers.get()).thenReturn(this.manager);
        when(this.manager.loadPlugin(this.file)).thenReturn(null);

        assertThrows(InvalidPluginException.class, () -> this.loader.loadPlugin(this.file));
    }

    @Test
    void reportsABadDescriptionAsABadPlugin() throws Exception {
        InvalidDescriptionException cause = new InvalidDescriptionException("broken");
        when(this.managers.get()).thenReturn(this.manager);
        when(this.manager.loadPlugin(this.file)).thenThrow(cause);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.loader.loadPlugin(this.file));

        assertSame(cause, thrown.getCause());
    }

    @Test
    void readsTheDescriptionInAJar(@Mock PluginArchive archive) throws Exception {
        PluginDescriptionFile description = new PluginDescriptionFile("a", "1", "a.Main");
        Descriptor descriptor = new Descriptor(DescriptorKind.LEGACY, description, List.of(), true);
        when(this.archives.open(this.file.toPath())).thenReturn(archive);
        when(this.reader.read(archive)).thenReturn(Optional.of(descriptor));

        PluginDescriptionFile read = this.loader.getPluginDescription(this.file);

        assertSame(description, read);
    }

    @Test
    void rejectsAJarWithNoDescription(@Mock PluginArchive archive) throws Exception {
        when(this.archives.open(this.file.toPath())).thenReturn(archive);
        when(this.reader.read(archive)).thenReturn(Optional.empty());

        assertThrows(InvalidDescriptionException.class, () -> this.loader.getPluginDescription(this.file));
    }

    @Test
    void reportsAnUnreadableJarAsABadDescription() throws Exception {
        IOException cause = new IOException("broken");
        when(this.archives.open(this.file.toPath())).thenThrow(cause);

        InvalidDescriptionException thrown = assertThrows(InvalidDescriptionException.class,
                () -> this.loader.getPluginDescription(this.file));

        assertSame(cause, thrown.getCause());
    }

    @Test
    void reportsAFileThatIsNotAJarAsABadDescription() throws Exception {
        ProviderNotFoundException cause = new ProviderNotFoundException("broken");
        when(this.archives.open(this.file.toPath())).thenThrow(cause);
        InvalidDescriptionException thrown = assertThrows(InvalidDescriptionException.class,
                () -> this.loader.getPluginDescription(this.file));
        assertSame(cause, thrown.getCause());
    }

    @Test
    void acceptsJarFiles() {
        Pattern[] filters = this.loader.getPluginFileFilters();

        assertArrayEquals(new String[]{"\\.jar$"}, Arrays.stream(filters).map(Pattern::pattern).toArray());
    }

    @Test
    void findsTheEventHandlersOfAListener(@Mock Listener listener) {
        Map<Class<? extends Event>, Set<RegisteredListener>> found = new HashMap<>();
        when(this.scanner.scan(listener, this.plugin)).thenReturn(found);

        Map<Class<? extends Event>, Set<RegisteredListener>> listeners =
                this.loader.createRegisteredListeners(listener, this.plugin);

        assertSame(found, listeners);
    }

    @Test
    void enablesThroughThePluginManager() {
        when(this.managers.get()).thenReturn(this.manager);

        this.loader.enablePlugin(this.plugin);

        verify(this.manager).enablePlugin(this.plugin);
    }

    @Test
    void disablesThroughThePluginManager() {
        when(this.managers.get()).thenReturn(this.manager);

        this.loader.disablePlugin(this.plugin);

        verify(this.manager).disablePlugin(this.plugin);
    }
}
