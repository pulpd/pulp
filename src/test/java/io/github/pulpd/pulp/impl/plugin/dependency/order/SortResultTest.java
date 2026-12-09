package io.github.pulpd.pulp.impl.plugin.dependency.order;

import java.util.ArrayList;
import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.Dependency;
import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import io.github.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import io.github.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import io.github.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortResultTest {

    private final PluginCandidate candidate = PluginCandidates.candidate("A");

    private final LoadFailure failure = new LoadFailure("A", "test failure");

    @Test
    void copiesBothLists() {
        List<PluginCandidate> order = new ArrayList<>(List.of(this.candidate));
        List<LoadFailure> failures = new ArrayList<>(List.of(this.failure));

        SortResult result = new SortResult(order, failures);
        order.clear();
        failures.clear();

        assertEquals(List.of(this.candidate), result.order());
        assertEquals(List.of(this.failure), result.failures());
        assertThrows(UnsupportedOperationException.class, () -> result.order().clear());
    }
}
