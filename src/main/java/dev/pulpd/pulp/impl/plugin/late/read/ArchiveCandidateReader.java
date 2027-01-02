package dev.pulpd.pulp.impl.plugin.late.read;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import dev.pulpd.pulp.impl.plugin.source.archive.ArchiveOpener;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Reads a jar by opening it as an archive and reading the descriptor inside.
 */
public final class ArchiveCandidateReader implements CandidateReader {

    private final ArchiveOpener opener;
    private final DescriptorReader descriptors;

    /**
     * Creates a reader.
     *
     * @param opener opens a jar
     * @param descriptors reads the descriptors of an open jar
     */
    public ArchiveCandidateReader(ArchiveOpener opener, DescriptorReader descriptors) {
        this.opener = opener;
        this.descriptors = descriptors;
    }

    @Override
    public PluginCandidate read(Path jar) throws InvalidPluginException, InvalidDescriptionException {
        PluginArchive archive = open(jar);
        try {
            Optional<Descriptor> descriptor = this.descriptors.read(archive);
            if (descriptor.isEmpty()) throw new InvalidPluginException(jar.getFileName() + " has no plugin descriptor");
            return new PluginCandidate(archive, descriptor.get());
        } catch (IOException e) {
            InvalidPluginException failure = new InvalidPluginException("Could not read " + jar.getFileName(), e);
            close(archive, failure);
            throw failure;
        } catch (InvalidPluginException | InvalidDescriptionException | RuntimeException e) {
            close(archive, e);
            throw e;
        }
    }

    private PluginArchive open(Path jar) throws InvalidPluginException {
        try {
            return this.opener.open(jar);
        } catch (IOException e) {
            throw new InvalidPluginException("Could not open " + jar.getFileName(), e);
        }
    }

    private void close(PluginArchive archive, Exception cause) {
        try {
            archive.close();
        } catch (IOException e) {
            cause.addSuppressed(e);
        }
    }
}
