package dev.pulpd.pulp.impl.plugin.library.coordinates;

import java.util.List;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DescriptionFileLibraryCoordinatesTest {

    @Mock
    private PluginDescriptionFile description;

    @Mock
    private PluginMeta other;

    private final DescriptionFileLibraryCoordinates coordinates = new DescriptionFileLibraryCoordinates();

    @Test
    void listsTheLibrariesOfAPluginYml() {
        when(this.description.getLibraries()).thenReturn(List.of("com.google.code.gson:gson:2.11.0"));

        assertEquals(List.of("com.google.code.gson:gson:2.11.0"), this.coordinates.of(this.description));
    }

    @Test
    void listsNothingForTheMetadataThatIsNotFromAPluginYml() {
        assertEquals(List.of(), this.coordinates.of(this.other));
    }
}
