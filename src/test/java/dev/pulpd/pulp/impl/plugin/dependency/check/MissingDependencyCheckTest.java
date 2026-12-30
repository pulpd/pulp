package dev.pulpd.pulp.impl.plugin.dependency.check;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static dev.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class MissingDependencyCheckTest {

    private MissingDependencyCheck check;

    @BeforeEach
    void setUp() {
        this.check = new MissingDependencyCheck(NameKeys.lowerCase());
    }

    @Test
    void findsNothingWhenEveryRequiredDependencyIsPresent() {
        PluginCandidate a = candidate("A", dependency("b", true, DependencyPosition.BEFORE));
        PluginCandidate b = candidate("B");

        List<LoadFailure> failures = this.check.find(List.of(a, b));

        assertEquals(List.of(), failures);
    }

    @Test
    void ignoresAMissingOptionalDependency() {
        PluginCandidate a = candidate("A", dependency("Gone", false, DependencyPosition.BEFORE));

        List<LoadFailure> failures = this.check.find(List.of(a));

        assertEquals(List.of(), failures);
    }

    @Test
    void failsAPluginWhoseRequiredDependencyIsMissing() {
        PluginCandidate a = candidate("A", dependency("Gone", true, DependencyPosition.BEFORE));

        List<LoadFailure> failures = this.check.find(List.of(a));

        assertEquals(List.of(new LoadFailure("A", "missing required dependency Gone")), failures);
    }

    @Test
    void failsPluginsThatRequireAFailedPlugin() {
        PluginCandidate b = candidate("B", dependency("A", true, DependencyPosition.BEFORE));
        PluginCandidate a = candidate("A", dependency("Gone", true, DependencyPosition.BEFORE));

        List<LoadFailure> failures = this.check.find(List.of(b, a));

        assertEquals(List.of(new LoadFailure("A", "missing required dependency Gone"),
                new LoadFailure("B", "missing required dependency A")), failures);
    }
}
