package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;

/**
 * Constructs a {@link JoinedClassLookup}.
 */
@FunctionalInterface
public interface JoinedClassLookupConstructor {

    /**
     * Constructs one lookup.
     *
     * @param registry the plugins that have a class loader
     * @param joinedKeys the name keys of the plugins to ask, in order
     * @param searcher asks the open plugins one after another
     * @return the new lookup
     */
    ClassLookup create(LoaderRegistry registry, List<String> joinedKeys, FinderSearcher searcher);
}
