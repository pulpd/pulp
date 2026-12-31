package dev.pulpd.pulp.impl.plugin.library.resolve;

import java.nio.file.Path;
import java.util.List;

import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MavenLibraryPathsTest {

    private static final String GSON = "com.google.code.gson:gson:2.11.0";

    @Mock
    private MavenLibraryResolverFactory resolvers;

    @Mock
    private MavenLibraryResolver resolver;

    @Mock
    private LibraryStoreFactory stores;

    @Mock
    private CollectingLibraryStore store;

    private MavenLibraryPaths paths;

    @BeforeEach
    void setUp() {
        this.paths = new MavenLibraryPaths(this.resolvers, this.stores);
        when(this.resolvers.create()).thenReturn(this.resolver);
    }

    @Test
    void returnsThePathsOfTheStore() {
        when(this.stores.create()).thenReturn(this.store);
        when(this.store.paths()).thenReturn(List.of(Path.of("gson.jar")));

        List<Path> found = this.paths.resolve(List.of(GSON));

        assertEquals(List.of(Path.of("gson.jar")), found);
    }

    @Test
    void addsEveryCoordinateAsADependencyThenResolvesIntoTheStore() {
        when(this.stores.create()).thenReturn(this.store);
        when(this.store.paths()).thenReturn(List.of());

        this.paths.resolve(List.of(GSON, "org.slf4j:slf4j-api:2.0.16"));

        InOrder order = inOrder(this.resolver);
        order.verify(this.resolver).addDependency(new Dependency(new DefaultArtifact(GSON), null));
        order.verify(this.resolver)
                .addDependency(new Dependency(new DefaultArtifact("org.slf4j:slf4j-api:2.0.16"), null));
        order.verify(this.resolver).register(this.store);
    }

    @Test
    void reportsAnInvalidCoordinateAsALibraryLoadingException() {
        LibraryLoadingException thrown = assertThrows(LibraryLoadingException.class,
                () -> this.paths.resolve(List.of("not-a-coordinate")));

        assertEquals("Invalid library not-a-coordinate", thrown.getMessage());
        assertInstanceOf(IllegalArgumentException.class, thrown.getCause());
    }

    @Test
    void letsADownloadFailureThrough() {
        when(this.stores.create()).thenReturn(this.store);
        LibraryLoadingException failure = new LibraryLoadingException("Error resolving libraries");
        doThrow(failure).when(this.resolver).register(this.store);

        LibraryLoadingException thrown = assertThrows(LibraryLoadingException.class,
                () -> this.paths.resolve(List.of(GSON)));

        assertSame(failure, thrown);
    }
}
