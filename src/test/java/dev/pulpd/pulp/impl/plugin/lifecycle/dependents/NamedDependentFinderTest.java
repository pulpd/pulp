package dev.pulpd.pulp.impl.plugin.lifecycle.dependents;

import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static dev.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;

class NamedDependentFinderTest {

    private final NamedDependentFinder finder = new NamedDependentFinder(NameKeys.lowerCase());

    private final PluginCandidate core = candidate("Core");
    private final PluginCandidate shop = candidate("Shop", dependency("core", true, DependencyPosition.BEFORE));
    private final PluginCandidate bank = candidate("Bank", dependency("Shop", true, DependencyPosition.BEFORE));
    private final PluginCandidate map = candidate("Map", dependency("Core", false, DependencyPosition.BEFORE));
    private final PluginCandidate pins = candidate("Pins", dependency("Map", true, DependencyPosition.BEFORE));
    private final PluginCandidate other = candidate("Other");

    @Test
    void findsPluginsThatRequireTheGoneOneDirectlyAndThroughOthers() {
        List<PluginCandidate> loaded = List.of(this.core, this.shop, this.bank, this.other);

        assertEquals(Set.of("Shop", "Bank"), this.finder.find(this.core, loaded, List.of()));
    }

    @Test
    void ignoresPluginsThatOnlyListTheGoneOneAsOptionalWhenTheyAreNotEnabled() {
        List<PluginCandidate> loaded = List.of(this.core, this.map, this.pins);

        assertEquals(Set.of(), this.finder.find(this.core, loaded, List.of()));
    }

    @Test
    void includesEnabledPluginsThatListTheGoneOneAsOptionalAndThoseThatRequireThem() {
        List<PluginCandidate> loaded = List.of(this.core, this.map, this.pins, this.other);

        assertEquals(Set.of("Map", "Pins"), this.finder.find(this.core, loaded, List.of(this.map)));
    }

    @Test
    void keepsTheOrderOfTheLoadedPlugins() {
        List<PluginCandidate> loaded = List.of(this.shop, this.bank, this.core);

        assertEquals(List.of("Shop", "Bank"), List.copyOf(this.finder.find(this.core, loaded, List.of())));
    }

    @Test
    void findsNothingForAPluginNobodyNames() {
        assertEquals(Set.of(), this.finder.find(candidate("Unknown"), List.of(this.core, this.shop),
                List.of(this.core)));
    }

    @Test
    void neverReturnsTheGonePluginItself() {
        PluginCandidate selfish = candidate("Core", dependency("Core", true, DependencyPosition.BEFORE));

        assertEquals(Set.of(), this.finder.find(selfish, List.of(selfish), List.of(selfish)));
    }

    @Test
    void doesNotCountAPluginThatLoadsBeforeTheGoneOneAsItsDependent() {
        PluginCandidate early = candidate("Early", dependency("Core", false, DependencyPosition.AFTER));
        List<PluginCandidate> loaded = List.of(this.core, early);

        assertEquals(Set.of(), this.finder.find(this.core, loaded, loaded));
    }

    @Test
    void countsAnEnabledPluginThatTheGoneOneDeclaredItLoadsBefore() {
        PluginCandidate loadsFirst = candidate("Core", dependency("Late", false, DependencyPosition.AFTER));
        PluginCandidate late = candidate("late");
        PluginCandidate lateDependent = candidate("Dependent", dependency("Late", true, DependencyPosition.BEFORE));
        List<PluginCandidate> loaded = List.of(late, lateDependent, this.other);

        assertEquals(Set.of("late", "Dependent"), this.finder.find(loadsFirst, loaded, List.of(late)));
    }

    @Test
    void ignoresAPluginThatTheGoneOneLoadsBeforeWhenItIsNotEnabledYet() {
        PluginCandidate loadsFirst = candidate("Core", dependency("Late", false, DependencyPosition.AFTER));
        PluginCandidate late = candidate("Late");

        assertEquals(Set.of(), this.finder.find(loadsFirst, List.of(late), List.of()));
    }

    @Test
    void followsTheLoadsBeforeDeclarationsOfPluginsThatAlsoGo() {
        PluginCandidate second = candidate("Second", dependency("Core", true, DependencyPosition.BEFORE),
                dependency("Third", false, DependencyPosition.AFTER));
        PluginCandidate third = candidate("Third");
        List<PluginCandidate> loaded = List.of(second, third);

        assertEquals(Set.of("Second", "Third"), this.finder.find(this.core, loaded, List.of(second, third)));
    }
}
