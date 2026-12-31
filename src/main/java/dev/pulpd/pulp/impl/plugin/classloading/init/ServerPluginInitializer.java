package dev.pulpd.pulp.impl.plugin.classloading.init;

import java.nio.file.Path;

import dev.pulpd.pulp.impl.plugin.classloading.logging.PluginLoggerFactory;
import dev.pulpd.pulp.impl.plugin.classloading.logging.Slf4jPluginLoggerFactory;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.Server;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Initialises a plugin with the server, a data folder under the server's plugins folder, its jar
 * and a logger that writes to SLF4J.
 *
 * <p>Callers must only use plugins and folders on the default file system.
 *
 * @implNote Bukkit's API takes a {@link java.io.File}, so the data folder and the jar are
 *           converted with {@code Path.toFile()}, which fails on a non-default file system.
 */
public final class ServerPluginInitializer implements PluginInitializer {

    private final Server server;
    private final Path pluginsFolder;
    private final PluginLoggerFactory loggers;

    /**
     * Creates an initializer whose plugin loggers write to SLF4J.
     *
     * @param server the server the plugins run on
     * @param pluginsFolder the folder that holds one data folder per plugin
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public ServerPluginInitializer(Server server, Path pluginsFolder) {
        this(server, pluginsFolder, new Slf4jPluginLoggerFactory());
    }

    /**
     * Creates an initializer with every dependency injected.
     *
     * @param server the server the plugins are run on
     * @param pluginsFolder the folder that holds one data folder per plugin
     * @param loggers creates each plugin's logger
     */
    ServerPluginInitializer(Server server, Path pluginsFolder, PluginLoggerFactory loggers) {
        this.server = server;
        this.pluginsFolder = pluginsFolder;
        this.loggers = loggers;
    }

    /**
     * Calls {@code JavaPlugin.init(...)} with everything the plugin is given after construction.
     *
     * @param plugin the plugin that was just constructed
     * @param loader the plugin's class loader
     * @param meta the plugin's metadata, which must be a {@link PluginDescriptionFile}
     * @param archive the plugin's archive, which gives the plugin its file
     */
    @Override
    public void initialize(JavaPlugin plugin, ClassLoader loader, PluginMeta meta, PluginArchive archive) {
        if (!(meta instanceof PluginDescriptionFile description))
            throw new IllegalStateException(meta.getName() + " has no PluginDescriptionFile");
        plugin.init(this.server, description, this.pluginsFolder.resolve(meta.getName()).toFile(),
                archive.location().toFile(), loader, meta, this.loggers.create(meta.getName()));
    }
}
