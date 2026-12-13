package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Creates lookups that search every open plugin.
 */
public final class GlobalClassLookupFactory implements ClassLookupFactory {

    private final LoaderRegistry registry;
    private final NameKey keys;
    private final FinderSearcher searcher;
    private final GlobalClassLookupConstructor constructor;

    /**
     * Creates the factory.
     *
     * @param registry the plugins that have a class loader
     * @param keys turns plugin names into registry keys
     * @param searcher asks plugins one after another
     */
    @UnitTestIgnored(reason = "only wires default dependencies")
    public GlobalClassLookupFactory(LoaderRegistry registry, NameKey keys, FinderSearcher searcher) {
        this(registry, keys, searcher, GlobalClassLookup::new);
    }

    /**
     * Creates the factory with every dependency injected.
     *
     * @param registry the plugins that have a class loader
     * @param keys turns plugin names into registry keys
     * @param searcher asks plugins one after another
     * @param constructor constructs each lookup
     */
    GlobalClassLookupFactory(LoaderRegistry registry, NameKey keys, FinderSearcher searcher,
                             GlobalClassLookupConstructor constructor) {
        this.registry = registry;
        this.keys = keys;
        this.searcher = searcher;
        this.constructor = constructor;
    }

    @Override
    public ClassLookup create(Descriptor descriptor) {
        return this.constructor.create(this.registry, this.keys.of(descriptor.name()), this.searcher);
    }
}
