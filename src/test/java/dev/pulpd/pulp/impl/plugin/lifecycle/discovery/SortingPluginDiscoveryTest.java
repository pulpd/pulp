package dev.pulpd.pulp.impl.plugin.lifecycle.discovery;

import dev.pulpd.pulp.impl.plugin.dependency.order.LoadOrderSorter;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.scan.CandidateScanner;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SortingPluginDiscoveryTest {

    @Mock
    private CandidateScanner scanner;

    @Mock
    private LoadOrderSorter sorter;

    private SortingPluginDiscovery discovery;

    @BeforeEach
    void setUp() {
        this.discovery = new SortingPluginDiscovery(this.scanner, this.sorter);
    }

    @Test
    void sortsWhatTheScannerFinds() throws Exception {
        List<PluginCandidate> found = List.of(PluginCandidates.candidate());
        SortResult sorted = new SortResult(found, List.of());
        when(this.scanner.scan()).thenReturn(found);
        when(this.sorter.sort(found)).thenReturn(sorted);

        SortResult discovered = this.discovery.discover();

        assertSame(sorted, discovered);
    }

    @Test
    void passesOnAScanFailureWithoutSorting() throws Exception {
        IOException failure = new IOException("unreadable");
        when(this.scanner.scan()).thenThrow(failure);

        IOException thrown = assertThrows(IOException.class, () -> this.discovery.discover());

        assertSame(failure, thrown);
        verifyNoInteractions(this.sorter);
    }
}
