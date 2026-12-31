package dev.pulpd.pulp.impl.plugin.classloading.domain;

import java.net.MalformedURLException;
import java.net.URL;
import java.security.CodeSigner;
import java.security.CodeSource;
import java.security.ProtectionDomain;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.jspecify.annotations.Nullable;

/**
 * Gives a plugin's classes a code source that points at the plugin's jar.
 *
 * <p>A jar on a file system with no URL handler gets a code source with no location.
 *
 * @apiNote Plugins read the location with {@code getProtectionDomain().getCodeSource().getLocation()}
 *          to find their own jar.
 */
public final class LocationProtectionDomainFactory implements ProtectionDomainFactory {

    /**
     * Creates the factory.
     */
    public LocationProtectionDomainFactory() {}

    @Override
    public ProtectionDomain create(PluginArchive archive) {
        return new ProtectionDomain(new CodeSource(locationOf(archive), (CodeSigner[]) null), null);
    }

    private static @Nullable URL locationOf(PluginArchive archive) {
        try {
            return archive.locationUri().toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            return null;
        }
    }
}
