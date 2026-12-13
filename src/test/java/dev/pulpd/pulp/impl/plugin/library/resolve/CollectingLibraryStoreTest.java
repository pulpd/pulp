package dev.pulpd.pulp.impl.plugin.library.resolve;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CollectingLibraryStoreTest {

    private final CollectingLibraryStore store = new CollectingLibraryStore();

    @Test
    void startsEmpty() {
        assertEquals(List.of(), this.store.paths());
    }

    @Test
    void listsTheJarsInTheOrderTheyWereAdded() {
        this.store.addLibrary(Path.of("a.jar"));
        this.store.addLibrary(Path.of("b.jar"));

        assertEquals(List.of(Path.of("a.jar"), Path.of("b.jar")), this.store.paths());
    }

    @Test
    void handsOutACopyThatCannotBeChanged() {
        this.store.addLibrary(Path.of("a.jar"));

        List<Path> copy = this.store.paths();

        assertThrows(UnsupportedOperationException.class, () -> copy.add(Path.of("b.jar")));
    }
}
