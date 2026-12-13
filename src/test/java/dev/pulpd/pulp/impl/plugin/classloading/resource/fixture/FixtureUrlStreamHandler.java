package dev.pulpd.pulp.impl.plugin.classloading.resource.fixture;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

/**
 * A real URL handler whose connections connect to nothing/
 */
public final class FixtureUrlStreamHandler extends URLStreamHandler {

    /**
     * Opens a connection that connects to nothing.
     *
     * @param url the URL to open
     * @return a connection for the URL
     */
    @Override
    protected URLConnection openConnection(URL url) {
        return new FixtureUrlConnection(url);
    }
}
