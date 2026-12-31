package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;
import java.util.Map;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.jspecify.annotations.Nullable;

/**
 * Looks for a class in every open plugin except for the one asking.
 */
public final class GlobalClassLookup implements ClassLookup {

    private final LoaderRegistry registry;
    private final String ownKey;
    private final FinderSearcher searcher;

    /**
     * Creates a lookup for one plugin.
     *
     * @param registry the plugins that have a class loader
     * @param ownKey the asking plugin's name key
     * @param searcher asks the open plugins one after another
     */
    public GlobalClassLookup(LoaderRegistry registry, String ownKey, FinderSearcher searcher) {
        this.registry = registry;
        this.ownKey = ownKey;
        this.searcher = searcher;
    }

    @Override
    public @Nullable Class<?> find(String className) {
        List<OwnClassFinder> others = this.registry.open().entrySet().stream()
                .filter(entry -> !entry.getKey().equals(this.ownKey))
                .map(Map.Entry::getValue)
                .toList();
        return this.searcher.search(others, className);
    }
}
