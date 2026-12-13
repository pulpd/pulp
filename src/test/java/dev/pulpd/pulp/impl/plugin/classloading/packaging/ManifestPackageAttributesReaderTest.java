package dev.pulpd.pulp.impl.plugin.classloading.packaging;

import java.util.jar.Attributes;
import java.util.jar.Manifest;

import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManifestPackageAttributesReaderTest {

    @Mock
    private PluginArchive archive;

    private final ManifestPackageAttributesReader reader = new ManifestPackageAttributesReader();

    @Test
    void readsTheSpecificationAndImplementationDetails() throws Exception {
        Manifest manifest = new Manifest();
        Attributes main = manifest.getMainAttributes();
        main.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        main.put(Attributes.Name.SPECIFICATION_TITLE, "st");
        main.put(Attributes.Name.SPECIFICATION_VERSION, "sv");
        main.put(Attributes.Name.SPECIFICATION_VENDOR, "sd");
        main.put(Attributes.Name.IMPLEMENTATION_TITLE, "it");
        main.put(Attributes.Name.IMPLEMENTATION_VERSION, "iv");
        main.put(Attributes.Name.IMPLEMENTATION_VENDOR, "id");
        when(this.archive.manifest()).thenReturn(manifest);

        assertEquals(new PackageAttributes("st", "sv", "sd", "it", "iv", "id"), this.reader.read(this.archive));
    }

    @Test
    void readsMissingKeysAsNull() throws Exception {
        when(this.archive.manifest()).thenReturn(new Manifest());

        assertEquals(new PackageAttributes(null, null, null, null, null, null), this.reader.read(this.archive));
    }

    @Test
    void readsAnArchiveWithoutAManifestAsAllNull() throws Exception {
        when(this.archive.manifest()).thenReturn(null);

        assertEquals(new PackageAttributes(null, null, null, null, null, null), this.reader.read(this.archive));
    }
}
