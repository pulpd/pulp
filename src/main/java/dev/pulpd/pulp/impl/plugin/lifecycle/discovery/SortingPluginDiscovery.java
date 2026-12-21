package dev.pulpd.pulp.impl.plugin.lifecycle.discovery;

import dev.pulpd.pulp.impl.plugin.dependency.order.LoadOrderSorter;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.scan.CandidateScanner;

import java.io.IOException;

/**
 * Scans for plugin candidates and sorts them with a {@link LoadOrderSorter}.
 */
public final class SortingPluginDiscovery implements PluginDiscovery {

    private final CandidateScanner scanner;
    private final LoadOrderSorter sorter;

    /**
     * Creates a discovery.
     *
     * @param scanner finds the candidates
     * @param sorter puts the candidates in load order
     */
    public SortingPluginDiscovery(CandidateScanner scanner, LoadOrderSorter sorter) {
        this.scanner = scanner;
        this.sorter = sorter;
    }

    @Override
    public SortResult discover() throws IOException {
        return this.sorter.sort(this.scanner.scan());
    }
}
