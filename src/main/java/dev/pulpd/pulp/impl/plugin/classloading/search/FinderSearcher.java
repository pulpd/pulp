package dev.pulpd.pulp.impl.plugin.classloading.search;

import java.util.Collection;

import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.jspecify.annotations.Nullable;

/**
 * Asks several plugins for a class one after another, until one is discovered that has it.
 */
@FunctionalInterface
public interface FinderSearcher {

    /**
     * Asks each plugin in order.
     *
     * @param finders the plugins to ask, in order
     * @param className the binary name of the class
     * @return the first class found, or {@code null} if no plugin has it
     */
    @Nullable Class<?> search(Collection<? extends OwnClassFinder> finders, String className);
}
