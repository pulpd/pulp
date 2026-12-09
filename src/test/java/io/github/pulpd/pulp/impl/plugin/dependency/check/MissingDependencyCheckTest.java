package io.github.pulpd.pulp.impl.plugin.dependency.check;

import java.util.List;

import io.github.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import io.github.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import io.github.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import io.github.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static io.github.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static io.github.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class MissingDependencyCheckTest {

    private MissingDependencyCheck check;

    @BeforeEach
    void setUp() {
        check = new MissingDependencyCheck(NameKeys.lowerCase());
    }

    @Test
    void findsNothingWhenEveryRequiredDependencyIsPresent() {
        PluginCandidate a = candidate("A", dependency("b", true, DependencyPosition.BEFORE));
        PluginCandidate b = candidate("B");

        assertEquals(List.of(), this.check.find(List.of(a, b)));
    }

    @Test
    void ignoresAMissingOptionalDependency() {
        PluginCandidate a = candidate("A", dependency("Gone", false, DependencyPosition.BEFORE));

        assertEquals(List.of(), this.check.find(List.of(a)));
    }

    @Test
    void failsAPluginWhoseRequiredDependencyIsMissing() {
        PluginCandidate a = candidate("A", dependency("Gone", true, DependencyPosition.BEFORE));

        assertEquals(List.of(new LoadFailure("A", "missing required dependency Gone")), this.check.find(List.of(a)));
    }

    @Test
    void failsPluginsThatRequireAFailedPlugin() {
        PluginCandidate b = candidate("B", dependency("A", true, DependencyPosition.BEFORE));
        PluginCandidate a = candidate("A", dependency("Gone", true, DependencyPosition.BEFORE));

        assertEquals(List.of(new LoadFailure("A", "missing required dependency Gone"),
                new LoadFailure("B", "missing required dependency A")), this.check.find(List.of(b, a)));
    }
}
