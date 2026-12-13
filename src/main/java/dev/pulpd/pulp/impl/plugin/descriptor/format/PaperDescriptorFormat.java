package dev.pulpd.pulp.impl.plugin.descriptor.format;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorFormat;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.PluginDescriptionFile;

/**
 * Parses Paper's {@code paper-plugin.yml}.
 *
 * <p>{@code has-open-classloader} is used to determine whether plugins that did not join this
 * plugin's classpath can load its classes. Defaults to {@code false}
 *
 * @apiNote {@code bootstrapper:} and {@code loader:} are rejected until Pulp implement Paper's
 *          bootstrap and plugin loader APIs.
 */
public final class PaperDescriptorFormat implements DescriptorFormat {

    private static final List<String> UNSUPPORTED_KEYS = List.of("bootstrapper", "loader");

    /**
     * Creates a {@code paper-plugin.yml} format.
     */
    public PaperDescriptorFormat() {}

    @Override
    public String entryName() {
        return "paper-plugin.yml";
    }

    @Override
    public Descriptor parse(byte[] content) throws InvalidDescriptionException {
        PluginDescriptionFile meta = new PluginDescriptionFile(new ByteArrayInputStream(content));
        YamlConfiguration yaml = yaml(content);
        for (String key: UNSUPPORTED_KEYS) {
            if (yaml.contains(key))
                throw new InvalidDescriptionException(meta.getName() + ": '" + key + "' in paper-plugin.yml is not supported yet.");
        }
        return new Descriptor(DescriptorKind.PAPER, meta, declaredDependencies(yaml, meta.getName()),
                yaml.getBoolean("has-open-classloader", false));
    }

    private List<Dependency> declaredDependencies(YamlConfiguration yaml, String plugin) throws InvalidDescriptionException {
        ConfigurationSection server = yaml.getConfigurationSection("dependencies/server");
        if (server == null) return List.of();
        List<Dependency> declared = new ArrayList<>();
        for (String name : server.getKeys(false)) {
            ConfigurationSection options = server.getConfigurationSection(name);
            if (options == null) options = new YamlConfiguration();
            declared.add(new Dependency(name, options.getBoolean("required", true),
                    position(options.getString("load", "OMIT"), plugin, name), options.getBoolean("join-classpath", true)));
        }
        return declared;
    }

    private static YamlConfiguration yaml(byte[] content) throws InvalidDescriptionException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().pathSeparator('/');
        try {
            yaml.loadFromString(new String(content, StandardCharsets.UTF_8));
        } catch (InvalidConfigurationException e) {
            throw new InvalidDescriptionException(e, "paper-plugin.yml is not valid YAML");
        }
        return yaml;
    }

    private static DependencyPosition position(String load, String plugin, String dependency) throws InvalidDescriptionException {
        return switch (load.toUpperCase(Locale.ROOT)) {
            case "BEFORE" -> DependencyPosition.BEFORE;
            case "AFTER" -> DependencyPosition.AFTER;
            case "OMIT" -> DependencyPosition.UNSPECIFIED;
            default -> throw new InvalidDescriptionException(plugin + ": unknown load '" + load + "' for dependency " + dependency);
        };
    }
}
