package io.github.pulpd.pulp.impl.plugin.dependency.order;

import java.util.List;

import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Decides the order plugins load in and which cannot load at all because of their dependencies.
 */
@FunctionalInterface
public interface LoadOrderSorter {

    /**
     * Sorts plugins into load order.
     *
     * @param candidates every plugin found, with unique names, in any order
     * @return the sorted plugins and load failures
     */
    SortResult sort(List<PluginCandidate> candidates);
}
