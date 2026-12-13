package dev.pulpd.pulp.impl.plugin.library.resolve;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import io.papermc.paper.plugin.loader.library.LibraryStore;

/**
 * Remembers the jar files that Paper's library resolve reports.
 *
 * @apiNote It is used by one resolution on one thread and then dropped.
 */
public class CollectingLibraryStore implements LibraryStore {

    private final List<Path> paths = new ArrayList<>();

    /**
     * Creates an empty store.
     */
    public CollectingLibraryStore() {}

    /**
     * Remembers a jar file.
     *
     * @param path the jar file
     */
    @Override
    public void addLibrary(Path path) {
        this.paths.add(path);
    }

    /**
     * Lists the jar files remembered so far.
     *
     * @return a copy of the jar files, in the order they were added
     */
    public List<Path> paths() {
        return List.copyOf(this.paths);
    }
}
