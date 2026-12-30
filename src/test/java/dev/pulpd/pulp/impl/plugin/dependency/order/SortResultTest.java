package dev.pulpd.pulp.impl.plugin.dependency.order;

import java.util.ArrayList;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SortResultTest {

    private PluginCandidate candidate;

    private final LoadFailure failure = new LoadFailure("A", "test failure");

    private List<PluginCandidate> order;

    private List<LoadFailure> failures;

    private SortResult result;

    @BeforeEach
    void setUp() {
        this.candidate = PluginCandidates.candidate();
        this.order = new ArrayList<>(List.of(this.candidate));
        this.failures = new ArrayList<>(List.of(this.failure));
        this.result = new SortResult(this.order, this.failures);
    }

    @Test
    void copiesTheOrder() {
        this.order.clear();

        List<PluginCandidate> copied = this.result.order();

        assertEquals(List.of(this.candidate), copied);
    }

    @Test
    void copiesTheFailures() {
        this.failures.clear();

        List<LoadFailure> copied = this.result.failures();

        assertEquals(List.of(this.failure), copied);
    }

    @Test
    void rejectsChangesToTheOrder() {
        assertThrows(UnsupportedOperationException.class, () -> this.result.order().clear());
    }
}
