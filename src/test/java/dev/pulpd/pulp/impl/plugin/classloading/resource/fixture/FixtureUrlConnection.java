package dev.pulpd.pulp.impl.plugin.classloading.resource.fixture;

import java.net.URL;
import java.net.URLConnection;

/**
 * A connection that connects to nothing.
 */
public final class FixtureUrlConnection extends URLConnection {

    /**
     * Creates a connection for a URL.
     *
     * @param url the URL the connection is for
     */
    public FixtureUrlConnection(URL url) {
        super(url);
    }

    /**
     * Does nothing as this connection reads nothing.
     */
    @Override
    public void connect() {}
}
