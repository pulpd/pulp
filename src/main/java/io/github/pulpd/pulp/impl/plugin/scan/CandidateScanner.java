package io.github.pulpd.pulp.impl.plugin.scan;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import io.github.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import io.github.pulpd.pulp.impl.plugin.key.NameKey;
import io.github.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.github.pulpd.pulp.impl.plugin.source.PluginSource;
import io.github.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.plugin.InvalidDescriptionException;
import org.slf4j.Logger;

/**
 * Turns archives from a {@link PluginSource} into plugin candidates, dropping any that cannot
 * become a plugin.
 */
public final class CandidateScanner {

    private final PluginSource source;
    private final DescriptorReader reader;
    private final Logger logger;
    private final NameKey keys;

    /**
     * Creates a scanner that compares plugin names ignoring case.
     *
     * @param source supplies the archives
     * @param reader reads each archive's descriptor
     * @param logger where dropped archives are reported
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public CandidateScanner(PluginSource source, DescriptorReader reader, Logger logger) {
        this(source, reader, logger, new LowerCaseNameKey());
    }

    /**
     * Creates a scanner with every dependency injected.
     *
     * @param source supplies the archives
     * @param reader reads each archive's descriptor
     * @param logger where dropped archives are reported
     * @param keys turns plugin names into comparable keys
     */
    CandidateScanner(PluginSource source, DescriptorReader reader, Logger logger, NameKey keys) {
        this.source = source;
        this.reader = reader;
        this.logger = logger;
        this.keys = keys;
    }

    /**
     * Reads every archive's descriptor.
     *
     * <p>An archive with no descriptor, a broken descriptor, or a plugin name an earlier archive
     * already took is logged, closed and dropped.
     *
     * @return the candidates, in the source's order; the caller owns their archives
     * @throws IOException if the source cannot be read
     */
    public List<PluginCandidate> scan() throws IOException {
        List<PluginCandidate> candidates = new ArrayList<>();
        Map<String, PluginCandidate> byName = new HashMap<>();
        for (PluginArchive archive : this.source.open()) {
            Optional<Descriptor> descriptor = read(archive);
            if (descriptor.isEmpty()) {
                close(archive);
                continue;
            }
            PluginCandidate candidate = new PluginCandidate(archive, descriptor.get());
            PluginCandidate earlier = byName.putIfAbsent(this.keys.of(candidate.name()), candidate);
            if (earlier != null) {
                this.logger.warn("Ambiguous plugin name '{}' in {} and {}; skipping {}", candidate.name(),
                        archive.location().getFileName(), earlier.archive().location().getFileName(),
                        archive.location().getFileName());
                close(archive);
                continue;
            }
            candidates.add(candidate);
        }
        return candidates;
    }

    private Optional<Descriptor> read(PluginArchive archive) {
        try {
            Optional<Descriptor> descriptor = this.reader.read(archive);
            if (descriptor.isEmpty())
                this.logger.warn("Skipping {} as it has no plugin descriptor", archive.location().getFileName());
            return descriptor;
        } catch (IOException | InvalidDescriptionException e) {
            this.logger.error("Could not read the descriptor of {}", archive.location().getFileName(), e);
            return Optional.empty();
        }
    }

    private void close(PluginArchive archive) {
        try {
            archive.close();
        } catch (IOException e) {
            this.logger.warn("Could not close {}", archive.location().getFileName(), e);
        }
    }
}
