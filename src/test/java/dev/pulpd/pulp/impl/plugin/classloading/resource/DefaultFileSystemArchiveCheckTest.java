package dev.pulpd.pulp.impl.plugin.classloading.resource;

import java.nio.file.FileSystem;
import java.nio.file.Path;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultFileSystemArchiveCheckTest {

    @Mock
    private PluginArchive archive;

    private DefaultFileSystemArchiveCheck check;

    @BeforeEach
    void setUp() {
        this.check = new DefaultFileSystemArchiveCheck();
    }

    @Test
    void acceptsAnArchiveOnTheDefaultFileSystem() {
        when(this.archive.location()).thenReturn(Path.of("shop.jar"));

        boolean onDefault = this.check.isOnDefaultFileSystem(this.archive);

        assertTrue(onDefault);
    }

    @Test
    void refusesAnArchiveOnAnotherFileSystem() throws Exception {
        try (FileSystem memory = Jimfs.newFileSystem(Configuration.unix())) {
            when(this.archive.location()).thenReturn(memory.getPath("/shop.jar"));

            boolean onDefault = this.check.isOnDefaultFileSystem(this.archive);

            assertFalse(onDefault);
        }
    }
}
