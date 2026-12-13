package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

/**
 * Creates lookups that search only the dependencies a plugin joined the classpath of.
 */
public final class JoinedClassLookupFactory implements ClassLookupFactory {

    private final LoaderRegistry registry;
    private final NameKey keys;
    private final FinderSearcher searcher;
    private final JoinedClassLookupConstructor constructor;

    /**
     * Creates the factory.
     *
     * @param registry the plugins that have a class loader
     * @param keys turns plugin names into registry keys
     * @param searcher asks plugins one after another
     */
    @UnitTestIgnored(reason = "only wires default dependencies")
    public JoinedClassLookupFactory(LoaderRegistry registry, NameKey keys, FinderSearcher searcher) {
        this(registry, keys, searcher, JoinedClassLookup::new);
    }

    /**
     * Creates the factory with every dependency injected.
     *
     * @param registry the plugins that have a class loader
     * @param keys turns plugin names into registry keys
     * @param searcher asks plugins one after another
     * @param constructor constructs each lookup
     */
    JoinedClassLookupFactory(LoaderRegistry registry, NameKey keys, FinderSearcher searcher,
                             JoinedClassLookupConstructor constructor) {
        this.registry = registry;
        this.keys = keys;
        this.searcher = searcher;
        this.constructor = constructor;
    }

    @Override
    public ClassLookup create(Descriptor descriptor) {
        List<String> joined = descriptor.dependencies().stream()
                .filter(Dependency::joinClasspath)
                .map(dependency -> this.keys.of(dependency.name()))
                .toList();
        return this.constructor.create(this.registry, joined, this.searcher);
    }
}
