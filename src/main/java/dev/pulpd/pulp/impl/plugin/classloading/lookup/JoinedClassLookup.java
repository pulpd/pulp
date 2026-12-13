package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.jspecify.annotations.Nullable;

/**
 * Looks for a class only in the plugins a plugin joined the classpath of.
 */
public final class JoinedClassLookup implements ClassLookup {

    private final LoaderRegistry registry;
    private final List<String> joinedKeys;
    private final FinderSearcher searcher;

    /**
     * Creates a lookup for one plugin.
     *
     * @param registry the plugins that have a class loader
     * @param joinedKeys the name keys of the plugins to ask, in order;
     *                   a plugin that is not registered is skipped
     * @param searcher asks the joined plugins one after another
     */
    public JoinedClassLookup(LoaderRegistry registry, List<String> joinedKeys, FinderSearcher searcher) {
        this.registry = registry;
        this.joinedKeys = List.copyOf(joinedKeys);
        this.searcher = searcher;
    }

    @Override
    public @Nullable Class<?> find(String className) {
        List<OwnClassFinder> joined = this.joinedKeys.stream()
                .map(this.registry::get)
                .filter(Objects::nonNull)
                .toList();
        return this.searcher.search(joined, className);
    }
}
