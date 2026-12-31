package dev.pulpd.pulp.impl.plugin.loader;

import dev.pulpd.pulp.impl.event.scan.AnnotationListenerScanner;
import dev.pulpd.pulp.impl.event.scan.ApiHandlerExecutorFactory;
import dev.pulpd.pulp.impl.event.scan.ListenerScanner;
import dev.pulpd.pulp.impl.event.scan.ReflectiveListenerMethods;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import dev.pulpd.pulp.impl.plugin.descriptor.format.LegacyDescriptorFormat;
import dev.pulpd.pulp.impl.plugin.descriptor.format.PaperDescriptorFormat;
import dev.pulpd.pulp.impl.plugin.source.JarPluginArchive;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.*;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.ProviderNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Provides Bukkit's {@link PluginLoader} service. It loads, enables and disables plugins, reads
 * the description of a plugin jar and finds the event handlers of a listener.
 *
 * <p>Plugin methods must be called from the server thread, after the server has been given to
 * Bukkit.
 *
 * @implNote The plugin manager is looked up on each call, so the service can be created before the
 *           server exists. A jar's {@code paper-plugin.yml} is read in preference to its
 *           {@code plugin.yml}.
 */
@SuppressWarnings("removal")
public final class PulpPluginLoader implements PluginLoader {

    private final Supplier<PluginManager> manager;
    private final ListenerScanner scanner;
    private final DescriptorReader reader;
    private final ArchiveOpener archives;

    /**
     * Creates a loader that uses the server's plugin manager.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public PulpPluginLoader() {
        this(Bukkit::getPluginManager,
                new AnnotationListenerScanner(new ReflectiveListenerMethods(),
                        new ApiHandlerExecutorFactory(LoggerFactory.getLogger(PulpPluginLoader.class)),
                        LoggerFactory.getLogger(PulpPluginLoader.class)),
                new DescriptorReader(List.of(new PaperDescriptorFormat(), new LegacyDescriptorFormat())),
                JarPluginArchive::open);
    }

    /**
     * Creates a loader with every dependency injected.
     *
     * @param manager gives the plugin manager to hand calls to
     * @param scanner finds the event handlers of a listener
     * @param reader reads the description inside a plugin archive
     * @param archives opens a plugin jar
     */
    public PulpPluginLoader(Supplier<PluginManager> manager, ListenerScanner scanner, DescriptorReader reader,
                            ArchiveOpener archives) {
        this.manager = manager;
        this.scanner = scanner;
        this.reader = reader;
        this.archives = archives;
    }

    @Override
    public Plugin loadPlugin(File file) throws InvalidPluginException {
        Plugin plugin;
        try {
            plugin = this.manager.get().loadPlugin(file);
        } catch (InvalidDescriptionException e) {
            throw new InvalidPluginException(e);
        }
        if (plugin == null) throw new InvalidPluginException(file + "is not a plugin");
        return plugin;
    }

    @Override
    public PluginDescriptionFile getPluginDescription(File file) throws InvalidDescriptionException {
        try (PluginArchive archive = this.archives.open(file.toPath())) {
            Descriptor descriptor = this.reader.read(archive)
                    .orElseThrow(() -> new InvalidDescriptionException(file + " has no plugin description"));
            return (PluginDescriptionFile) descriptor.meta();
        } catch (IOException | ProviderNotFoundException e) {
            throw new InvalidDescriptionException(e, "Could not read " + file);
        }
    }

    @Override
    public Pattern[] getPluginFileFilters() {
        return new Pattern[]{Pattern.compile("\\.jar$")};
    }

    @Override
    public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(Listener listener, Plugin plugin) {
        return this.scanner.scan(listener, plugin);
    }

    @Override
    public void enablePlugin(Plugin plugin) {
        this.manager.get().enablePlugin(plugin);
    }

    @Override
    public void disablePlugin(Plugin plugin) {
        this.manager.get().disablePlugin(plugin);
    }
}
