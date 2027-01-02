package dev.pulpd.pulp.impl.plugin.descriptor;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import dev.pulpd.pulp.impl.plugin.descriptor.format.LegacyDescriptorFormat;
import dev.pulpd.pulp.impl.plugin.descriptor.format.PaperDescriptorFormat;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.plugin.InvalidDescriptionException;

/**
 * Reads an archive's descriptor with the first format whose file the archive has.
 */
public final class DescriptorReader {

    private final List<DescriptorFormat> formats;

    /**
     * Creates a reader for {@code paper-plugin.yml} and {@code plugin.yml} descriptors. An
     * archive with both files is read from its {@code paper-plugin.yml}.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public DescriptorReader() {
        this(List.of(new PaperDescriptorFormat(), new LegacyDescriptorFormat()));
    }

    /**
     * Creates a reader that tries formats in order.
     *
     * @param formats the formats, highest priority first
     */
    public DescriptorReader(List<DescriptorFormat> formats) {
        this.formats = List.copyOf(formats);
    }

    /**
     * Reads the descriptor of one archive.
     *
     * @param archive the archive to read
     * @return the descriptor, or empty if the archive has no file any format reads
     * @throws IOException if the descriptor file cannot be read
     * @throws InvalidDescriptionException if the descriptor file is malformed or unsupported
     */
    public Optional<Descriptor> read(PluginArchive archive) throws IOException, InvalidDescriptionException {
        for (DescriptorFormat format : this.formats) {
            byte[] content = archive.read(format.entryName());
            if (content != null) return Optional.of(format.parse(content));
        }
        return Optional.empty();
    }
}
