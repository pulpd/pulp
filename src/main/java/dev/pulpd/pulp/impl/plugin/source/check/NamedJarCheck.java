package dev.pulpd.pulp.impl.plugin.source.check;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Takes a regular file whose name ends in {@code .jar}, ignoring case, to be a jar file.
 */
public final class NamedJarCheck implements JarCheck {

    public NamedJarCheck() {}

    @Override
    public boolean isJar(Path file) {
        return Files.isRegularFile(file) && file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar");
    }
}
