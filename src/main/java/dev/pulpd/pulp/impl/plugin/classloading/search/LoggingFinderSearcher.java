package dev.pulpd.pulp.impl.plugin.classloading.search;

import java.io.UncheckedIOException;
import java.util.Collection;

import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Asks plugins for a class and logs a plugin that fails instead of letting the failure reach the asker.
 *
 * <p>A plugin fails when its jar is closed or unreadable; the search continues with the next
 * plugin. Other errors, such as a corrupt class are <strong>NOT</strong> caught.
 */
public final class LoggingFinderSearcher implements FinderSearcher {

    private final Logger logger;

    /**
     * Creates a searcher.
     *
     * @param logger where a failing plugin is reported
     */
    public LoggingFinderSearcher(Logger logger) {
        this.logger = logger;
    }

    @Override
    public @Nullable Class<?> search(Collection<? extends OwnClassFinder> finders, String className) {
        for (OwnClassFinder finder : finders) {
            try {
                Class<?> found = finder.findOwn(className);
                if (found != null) return found;
            } catch (UncheckedIOException e) {
                this.logger.warn("Could not load {} from {}", className, finder, e);
            }
        }
        return null;
    }
}
