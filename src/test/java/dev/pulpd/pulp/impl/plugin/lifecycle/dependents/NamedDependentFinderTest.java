package dev.pulpd.pulp.impl.plugin.lifecycle.dependents;

import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static dev.pulpd.pulp.impl.plugin.dependency.fixture.Dependencies.dependency;
import static dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class NamedDependentFinderTest {

    private NamedDependentFinder finder;

    @BeforeEach
    void setUp() {
        this.finder = new NamedDependentFinder(NameKeys.lowerCase());
    }

    @Test
    void findsPluginsThatRequireTheGoneOneDirectlyAndThroughOthers() {
        PluginCandidate core = candidate("Core");
        PluginCandidate shop = candidate("Shop", dependency("core", true, DependencyPosition.BEFORE));
        PluginCandidate bank = candidate("Bank", dependency("Shop", true, DependencyPosition.BEFORE));
        PluginCandidate other = candidate("Other");
        List<PluginCandidate> loaded = List.of(core, shop, bank, other);

        Set<String> found = this.finder.find(core, loaded, List.of());

        assertEquals(Set.of("Shop", "Bank"), found);
    }

    @Test
    void ignoresPluginsThatOnlyListTheGoneOneAsOptionalWhenTheyAreNotEnabled() {
        PluginCandidate core = candidate("Core");
        PluginCandidate map = candidate("Map", dependency("Core", false, DependencyPosition.BEFORE));
        PluginCandidate pins = candidate("Pins", dependency("Map", true, DependencyPosition.BEFORE));
        List<PluginCandidate> loaded = List.of(core, map, pins);

        Set<String> found = this.finder.find(core, loaded, List.of());

        assertEquals(Set.of(), found);
    }

    @Test
    void includesEnabledPluginsThatListTheGoneOneAsOptionalAndThoseThatRequireThem() {
        PluginCandidate core = candidate("Core");
        PluginCandidate map = candidate("Map", dependency("Core", false, DependencyPosition.BEFORE));
        PluginCandidate pins = candidate("Pins", dependency("Map", true, DependencyPosition.BEFORE));
        PluginCandidate other = candidate("Other");
        List<PluginCandidate> loaded = List.of(core, map, pins, other);

        Set<String> found = this.finder.find(core, loaded, List.of(map));

        assertEquals(Set.of("Map", "Pins"), found);
    }

    @Test
    void keepsTheOrderOfTheLoadedPlugins() {
        PluginCandidate core = candidate("Core");
        PluginCandidate shop = candidate("Shop", dependency("core", true, DependencyPosition.BEFORE));
        PluginCandidate bank = candidate("Bank", dependency("Shop", true, DependencyPosition.BEFORE));
        List<PluginCandidate> loaded = List.of(shop, bank, core);

        Set<String> found = this.finder.find(core, loaded, List.of());

        assertEquals(List.of("Shop", "Bank"), List.copyOf(found));
    }

    @Test
    void findsNothingForAPluginNobodyNames() {
        PluginCandidate core = candidate("Core");
        PluginCandidate shop = candidate("Shop", dependency("core", true, DependencyPosition.BEFORE));
        PluginCandidate unknown = candidate("Unknown");

        Set<String> found = this.finder.find(unknown, List.of(core, shop), List.of(core));

        assertEquals(Set.of(), found);
    }

    @Test
    void neverReturnsTheGonePluginItself() {
        PluginCandidate selfish = candidate("Core", dependency("Core", true, DependencyPosition.BEFORE));

        Set<String> found = this.finder.find(selfish, List.of(selfish), List.of(selfish));

        assertEquals(Set.of(), found);
    }

    @Test
    void doesNotCountAPluginThatLoadsBeforeTheGoneOneAsItsDependent() {
        PluginCandidate core = candidate("Core");
        PluginCandidate early = candidate("Early", dependency("Core", false, DependencyPosition.AFTER));
        List<PluginCandidate> loaded = List.of(core, early);

        Set<String> found = this.finder.find(core, loaded, loaded);

        assertEquals(Set.of(), found);
    }

    @Test
    void countsAnEnabledPluginThatTheGoneOneDeclaredItLoadsBefore() {
        PluginCandidate other = candidate("Other");
        PluginCandidate loadsFirst = candidate("Core", dependency("Late", false, DependencyPosition.AFTER));
        PluginCandidate late = candidate("late");
        PluginCandidate lateDependent = candidate("Dependent", dependency("Late", true, DependencyPosition.BEFORE));
        List<PluginCandidate> loaded = List.of(late, lateDependent, other);

        Set<String> found = this.finder.find(loadsFirst, loaded, List.of(late));

        assertEquals(Set.of("late", "Dependent"), found);
    }

    @Test
    void ignoresAPluginThatTheGoneOneLoadsBeforeWhenItIsNotEnabledYet() {
        PluginCandidate loadsFirst = candidate("Core", dependency("Late", false, DependencyPosition.AFTER));
        PluginCandidate late = candidate("Late");

        Set<String> found = this.finder.find(loadsFirst, List.of(late), List.of());

        assertEquals(Set.of(), found);
    }

    @Test
    void followsTheLoadsBeforeDeclarationsOfPluginsThatAlsoGo() {
        PluginCandidate core = candidate("Core");
        PluginCandidate second = candidate("Second", dependency("Core", true, DependencyPosition.BEFORE),
                dependency("Third", false, DependencyPosition.AFTER));
        PluginCandidate third = candidate("Third");
        List<PluginCandidate> loaded = List.of(second, third);

        Set<String> found = this.finder.find(core, loaded, List.of(second, third));

        assertEquals(Set.of("Second", "Third"), found);
    }
}
