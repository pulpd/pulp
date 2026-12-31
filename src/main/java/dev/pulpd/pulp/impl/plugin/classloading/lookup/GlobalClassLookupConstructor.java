package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;

/**
 * Constructs a {@link GlobalClassLookup}.
 */
@FunctionalInterface
public interface GlobalClassLookupConstructor {

    /**
     * Constructs one lookup.
     *
     * @param registry the plugins that have a class loader
     * @param ownKey the asking plugin's name key
     * @param searcher asks the open plugins one after another
     * @return the new lookup
     */
    ClassLookup create(LoaderRegistry registry, String ownKey, FinderSearcher searcher);
}
