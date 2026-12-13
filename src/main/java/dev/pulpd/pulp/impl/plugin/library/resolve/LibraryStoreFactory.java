package dev.pulpd.pulp.impl.plugin.library.resolve;

/**
 * Creates the store that collects the jar files of one resolution.
 */
@FunctionalInterface
public interface LibraryStoreFactory {

    /**
     * Creates an empty store.
     *
     * @return a new store
     */
    CollectingLibraryStore create();
}
