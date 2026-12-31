package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.Map;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;

/**
 * Picks the lookup by descriptor format. {@code plugin.yml} plugins search globally, {@code paper-plugin.yml}
 * plugins search only their joined dependencies.
 */
public final class KindClassLookupFactory implements ClassLookupFactory {

    private final Map<DescriptorKind, ClassLookupFactory> byKind;

    /**
     * Creates the factory with a global lookup for {@code plugin.yml} plugins and a joined
     * dependency lookup for {@code paper-plugin.yml} plugins.
     *
     * @param registry the plugins that have a class loader
     * @param searcher asks plugins one after another
     */
    //@UnitTestIgnored(reason = "only wires the default dependencies")
    public KindClassLookupFactory(LoaderRegistry registry, FinderSearcher searcher) {
        this(KindClassLookupFactory.defaults(registry, new LowerCaseNameKey(), searcher));
    }

    /**
     * Creates the factory with every dependency injected.
     *
     * @param byKind the factory for each descriptor format
     */
    KindClassLookupFactory(Map<DescriptorKind, ClassLookupFactory> byKind) {
        this.byKind = Map.copyOf(byKind);
    }

    @Override
    public ClassLookup create(Descriptor descriptor) {
        ClassLookupFactory factory = this.byKind.get(descriptor.kind());
        if (factory == null)
            throw new IllegalStateException("No class lookup for " + descriptor.kind());
        return factory.create(descriptor);
    }

    private static Map<DescriptorKind, ClassLookupFactory> defaults(LoaderRegistry registry, NameKey keys, FinderSearcher searcher) {
        return Map.of(
                DescriptorKind.LEGACY, new GlobalClassLookupFactory(registry, keys, searcher),
                DescriptorKind.PAPER, new JoinedClassLookupFactory(registry, keys, searcher));
    }
}
