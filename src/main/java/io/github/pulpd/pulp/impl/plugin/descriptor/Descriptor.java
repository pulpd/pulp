package io.github.pulpd.pulp.impl.plugin.descriptor;

import java.util.List;
import java.util.Objects;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.papermc.paper.plugin.configuration.PluginMeta;

/**
 * Describes a plugin as declared in its descriptor file.
 *
 * @param kind the format the plugin declared itself with
 * @param meta the plugin's metadata
 * @param dependencies the other plugins this one names
 */
public record Descriptor(DescriptorKind kind, PluginMeta meta, List<Dependency> dependencies) {

    /**
     * Checks the components and copies the dependency list.
     *
     * @param kind the format the plugin declared itself with
     * @param meta the plugin's metadata
     * @param dependencies the other plugins this one names
     */
    public Descriptor {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(meta, "meta");
        dependencies = List.copyOf(dependencies);
    }

    /**
     * Returns the plugin's name.
     *
     * <p>Names are unique on a server and compared ignoring case.
     *
     * @return the name from the plugin's metadata
     */
    public String name() {
        return meta().getName();
    }
}
