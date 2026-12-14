package dev.pulpd.pulp.impl.plugin.library.loader;

import java.nio.file.Path;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.library.coordinates.LibraryCoordinates;
import dev.pulpd.pulp.impl.plugin.library.resolve.LibraryPaths;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResolvingLibraryClassesFactoryTest {

    @Mock
    private LibraryCoordinates coordinates;

    @Mock
    private LibraryPaths paths;

    @Mock
    private LibraryLoaderFactory loaders;

    @Mock
    private LibraryClasses none;

    @Mock
    private LibraryClasses loaded;

    @Mock
    private Logger logger;

    @Mock
    private PluginMeta meta;

    private ResolvingLibraryClassesFactory factory() {
        return new ResolvingLibraryClassesFactory(this.coordinates, this.paths, this.loaders, this.none, this.logger);
    }

    @Test
    void givesAPluginWithNoLibrariesTheEmptyLibrariesWithoutDownloadingAnything() {
        when(this.coordinates.of(this.meta)).thenReturn(List.of());

        assertSame(this.none, factory().create(this.meta));
        verifyNoInteractions(this.paths, this.loaders, this.logger);
    }

    @Test
    void downloadsThenLoadsTheLibrariesAndSaysSo() {
        List<String> wanted = List.of("com.google.code.gson:gson:2.11.0");
        List<Path> jars = List.of(Path.of("gson.jar"));
        when(this.meta.getName()).thenReturn("Shop");
        when(this.coordinates.of(this.meta)).thenReturn(wanted);
        when(this.paths.resolve(wanted)).thenReturn(jars);
        when(this.loaders.create("Shop", jars)).thenReturn(this.loaded);

        assertSame(this.loaded, factory().create(this.meta));
        verify(this.logger).info("[{}] Loading {} libraries... please wait", "Shop", 1);
    }
}
