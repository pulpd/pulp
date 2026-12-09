package io.github.pulpd.pulp.impl.plugin.source.fixture;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/**
 * Writes small jars for tests
 */
public final class TestJars {

    private TestJars() {}

    /**
     * Writes a jar holding the given entries.
     *
     * @param out the jar to write
     * @param entries entry path to contents
     * @return {@code out}
     * @throws IOException if the jar cannot be written
     */
    public static Path jar(Path out, Map<String, byte[]> entries) throws IOException {
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(out))) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                jar.putNextEntry(new JarEntry(entry.getKey()));
                jar.write(entry.getValue());
                jar.closeEntry();
            }
        }
        return out;
    }
}
