package dev.pulpd.pulp.impl.plugin.scan.factory;

import dev.pulpd.pulp.impl.plugin.scan.CandidateScanner;
import dev.pulpd.pulp.impl.plugin.source.PluginSource;

/**
 * Creates the {@link CandidateScanner} that reads one source.
 */
@FunctionalInterface
public interface CandidateScannerFactory {

    /**
     * Creates a scanner for a source.
     *
     * @param source supplies the archives to scan
     * @return the scanner
     */
    CandidateScanner create(PluginSource source);
}
