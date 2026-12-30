package dev.pulpd.pulp.impl.plugin.classloading.init;

import java.nio.file.Path;
import java.util.logging.Logger;

import dev.pulpd.pulp.impl.plugin.classloading.logging.PluginLoggerFactory;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.Server;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServerPluginInitializerTest {

    @Mock
    private Server server;

    @Mock
    private JavaPlugin plugin;

    private final ClassLoader loader = ServerPluginInitializerTest.class.getClassLoader();

    @Mock
    private PluginArchive archive;

    @Mock
    private PluginDescriptionFile description;

    @Mock
    private PluginLoggerFactory loggers;

    private final Path pluginsFolder = Path.of("plugins");

    private final Path jarPath = Path.of("shop.jar");

    private final Logger logger = Logger.getAnonymousLogger();

    private ServerPluginInitializer initializer;

    @BeforeEach
    void setUp() {
        this.initializer = new ServerPluginInitializer(this.server, this.pluginsFolder, this.loggers);
    }

    @Test
    void initialisesThePluginWithTheDataFolderUnderThePluginsFolderAndTheJar() {
        when(this.description.getName()).thenReturn("Shop");
        when(this.archive.location()).thenReturn(this.jarPath);
        when(this.loggers.create("Shop")).thenReturn(this.logger);

        this.initializer.initialize(this.plugin, this.loader, this.description, this.archive);

        verify(this.plugin).init(eq(this.server), eq(this.description),
                eq(this.pluginsFolder.resolve("Shop").toFile()), eq(this.jarPath.toFile()), eq(this.loader),
                eq(this.description), eq(this.logger));
    }

    @Test
    void refusesMetadataThatIsNotADescriptionFile() {
        PluginMeta other = mock(PluginMeta.class);
        when(other.getName()).thenReturn("Shop");

        assertThrows(IllegalStateException.class, () -> this.initializer.initialize(this.plugin, this.loader, other, this.archive));

        verifyNoInteractions(this.plugin);
    }
}
