package io.github.pulpd.pulp.impl.plugin.descriptor;

import org.bukkit.plugin.InvalidDescriptionException;

/**
 * Parses one descriptor file format, such as {@code plugin.yml}, into a {@link Descriptor}
 */
public interface DescriptorFormat {

    /**
     * Names the file this format reads.
     *
     * @return the path of the descriptor inside an archive, such as {@code plugin.yml}
     */
    String entryName();

    /**
     * Parses the contents of a descriptor file.
     *
     * @param content the file's bytes, encoded as UTF-8
     * @return the parsed descriptor
     * @throws InvalidDescriptionException if the file is malformed or uses a feature Pulp doesn't support
     */
    Descriptor parse(byte[] content) throws InvalidDescriptionException;
}
