package dev.pulpd.pulp.impl.plugin.classloading.packaging;

import java.io.IOException;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;

/**
 * Reads package details from the main section of an archive's manifest.
 */
public final class ManifestPackageAttributesReader implements PackageAttributesReader {

    /**
     * Creates the reader.
     */
    public ManifestPackageAttributesReader() {}

    @Override
    public PackageAttributes read(PluginArchive archive) throws IOException {
        Manifest manifest = archive.manifest();
        if (manifest == null) return new PackageAttributes(null, null, null, null, null, null);
        Attributes main = manifest.getMainAttributes();
        return new PackageAttributes(main.getValue(Attributes.Name.SPECIFICATION_TITLE),
                main.getValue(Attributes.Name.SPECIFICATION_VERSION),
                main.getValue(Attributes.Name.SPECIFICATION_VENDOR),
                main.getValue(Attributes.Name.IMPLEMENTATION_TITLE),
                main.getValue(Attributes.Name.IMPLEMENTATION_VERSION),
                main.getValue(Attributes.Name.IMPLEMENTATION_VENDOR));

    }
}
