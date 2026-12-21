package dev.pulpd.pulp.impl.plugin.lifecycle.discovery;

import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;

import java.io.IOException;

/**
 * Finds the plugins on the server and puts them in load order.
 */
@FunctionalInterface
public interface PluginDiscovery {

    /**
     * Scans for plugins and sorts them.
     *
     * @return the plugins that can load, in load order, and the ones that cannot
     * @throws IOException if the plugins cannot be listed
     */
    SortResult discover() throws IOException;
}
