package dev.pulpd.pulp.impl.plugin.classloading.filter.fixture;

import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public final class ServingClassLoader extends ClassLoader {

    private final URL url;

    /**
     * Creates a loader that serves the given URL for every file.
     *
     * @param url the URL that returned for any file name
     */
    public ServingClassLoader(URL url) {
        super(null);
        this.url = url;
    }

    /**
     * Finds the one file this loader serves.
     * @param name the file name, ignored
     * @return the served URL
     */
    @Override
    protected URL findResource(String name) {
        return this.url;
    }

    /**
     * Lists the one file this loader serves
     *
     * @param name the file name, ignored
     * @return an enumeration of the served URL
     */
    @Override
    protected Enumeration<URL> findResources(String name) {
        return Collections.enumeration(List.of(this.url));
    }
}
