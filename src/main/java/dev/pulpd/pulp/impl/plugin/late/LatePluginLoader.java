package dev.pulpd.pulp.impl.plugin.late;

import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

/**
 * Loads plugins after the server has started without enabling them.
 *
 * <p>Callers must call every method from the server thread.
 */
public interface LatePluginLoader {

    /**
     * Loads the plugin in one jar.
     *
     * @param jar the jar to load
     * @return the loaded plugin, or null if the path is not a jar file
     * @throws InvalidPluginException if the plugin cannot be loaded
     * @throws InvalidDescriptionException if its descriptor is not valid
     * @throws UnknownDependencyException if a plugin it requires is not loaded
     */
    @Nullable JavaPlugin load(Path jar) throws InvalidPluginException, InvalidDescriptionException;

    /**
     * Loads the plugins in the jars of a folder, in dependency order. Plugins that cannot be
     * loaded are logged and excluded.
     *
     * @param folder the folders to read
     * @return the loaded plugins, in order
     * @throws IllegalArgumentException if the path is not a folder
     */
    List<JavaPlugin> loadFolder(Path folder);

    /**
     * Loads the plugins in the jars among some files, in dependency order. Plugins that cannot be
     * loaded are logged and left out, and files that are not jars are ignored.
     *
     * @param files the files to read
     * @return the loaded plugins, in order
     */
    List<JavaPlugin> loadFiles(List<Path> files);
}
