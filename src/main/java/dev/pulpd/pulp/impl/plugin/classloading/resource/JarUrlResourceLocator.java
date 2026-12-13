package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.jspecify.annotations.Nullable;

/**
 * Turns a file in a plugin archive into a standard {@code jar:} URL.
 *
 * @apiNote Only a jar on the default file system can have such a URL. The JDK opens these URLs
 *          itself and keeps the jar open in its own cache, which can lock the file on Windows.
 *          The URL breaks if the jar's folder has a {@code !} in its path. A name that starts
 *          with a slash is not a file in a jar, so it has no URL.
 */
public final class JarUrlResourceLocator implements ResourceLocator {

    /**
     * Creates the locator.
     */
    public JarUrlResourceLocator() {}

    /**
     * Builds the {@code jar:} URL of a file, if the archive has it.
     *
     * @param archive the archive that may hold the file
     * @param name the file's path inside the archive
     * @return the file's {@code jar:} URL, or {@code null} if the archive does not have the file
     *         or the name starts with a slash
     * @throws IOException if the archive cannot be checked, or the URL cannot be built
     */
    @Override
    public @Nullable URL locate(PluginArchive archive, String name) throws IOException {
        if (name.startsWith("/") || !archive.contains(name)) return null;
        return URI.create("jar:" + archive.locationUri() + "!/" + encode(name)).toURL();
    }

    private static String encode(String name) throws IOException {
        try {
            return new URI(null, null, "/" + name, null).toASCIIString().substring(1);
        } catch (URISyntaxException e) {
            throw new IOException("Cannot encode " + name, e);
        }
    }
}
