package io.github.pulpd.pulp.impl.plugin.dependency.order;

import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;

/**
 * Holds the outcome of sorting plugins into load order.
 *
 * @param order the plugins that can load, in the order they should load
 * @param failures the plugins that cannot load, with the reason for each
 */
public record SortResult(List<PluginCandidate> order, List<LoadFailure> failures) {

    /**
     * Copies both lists.
     *
     * @param order the plugins that can load, in order
     * @param failures the plugins that cannot load
     */
    public SortResult {
        order = List.copyOf(order);
        failures = List.copyOf(failures);
    }
}
