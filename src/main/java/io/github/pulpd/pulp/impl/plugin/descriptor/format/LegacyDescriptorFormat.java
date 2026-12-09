package io.github.pulpd.pulp.impl.plugin.descriptor.format;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorFormat;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.github.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.PluginDescriptionFile;

/**
 * Parses Bukkit's {@code plugin.yml} with Paper API's own {@link PluginDescriptionFile}
 */
public final class LegacyDescriptorFormat implements DescriptorFormat {

    /**
     * Creates a {@code plugin.yml} format.
     */
    public LegacyDescriptorFormat() {}

    @Override
    public String entryName() {
        return "plugin.yml";
    }

    @Override
    public Descriptor parse(byte[] content) throws InvalidDescriptionException {
        PluginDescriptionFile meta = new PluginDescriptionFile(new ByteArrayInputStream(content));
        List<Dependency> declared = new ArrayList<>();
        meta.getDepend().forEach(name -> declared.add(new Dependency(name, true, DependencyPosition.BEFORE, true)));
        meta.getSoftDepend().forEach(name -> declared.add(new Dependency(name, false, DependencyPosition.BEFORE, true)));
        meta.getLoadBefore().forEach(name -> declared.add(new Dependency(name, false, DependencyPosition.AFTER, false)));
        return new Descriptor(DescriptorKind.LEGACY, meta, declared);
    }
}
