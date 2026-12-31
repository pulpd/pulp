package dev.pulpd.pulp.impl.plugin.late.plan;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.LoadOrderSorter;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import dev.pulpd.pulp.impl.plugin.source.PluginArchive;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SortingLoadPlannerTest {

    @Mock
    private LoadOrderSorter sorter;

    @Mock
    private NameKey keys;

    @Mock
    private PluginArchive archive;

    @Mock
    private PluginMeta meta;

    private SortingLoadPlanner planner;

    @BeforeEach
    void setUp() {
        this.planner = new SortingLoadPlanner(this.sorter, this.keys);
    }

    private static Dependency requires(String name) {
        return new Dependency(name, true, DependencyPosition.BEFORE, true);
    }

    @Test
    void reportsARequiredDependencyThatIsNotLive() {
        PluginCandidate candidate = PluginCandidates.candidate(requires("Vault"));
        NameKeys.lowerCase(this.keys);

        List<String> missing = this.planner.missing(candidate, List.of());

        assertEquals(List.of("Vault"), missing);
    }

    @Test
    void acceptsARequiredDependencyThatIsLive() {
        PluginCandidate candidate = PluginCandidates.candidate(requires("Vault"));
        PluginCandidate vault = PluginCandidates.candidate("vault");
        NameKeys.lowerCase(this.keys);

        List<String> missing = this.planner.missing(candidate, List.of(vault));

        assertEquals(List.of(), missing);
    }

    @Test
    void ignoresADependencyThatIsNotRequired() {
        PluginCandidate candidate = PluginCandidates.candidate(
                new Dependency("Vault", false, DependencyPosition.BEFORE, true));

        List<String> missing = this.planner.missing(candidate, List.of());

        assertEquals(List.of(), missing);
    }

    @Test
    void ordersTheNewPluginsAfterSortingThemWithTheLiveOnes() {
        PluginCandidate live = PluginCandidates.candidate();
        PluginCandidate added = PluginCandidates.candidate("Added");
        NameKeys.lowerCase(this.keys);
        when(this.sorter.sort(List.of(live, added))).thenReturn(new SortResult(List.of(live, added), List.of()));

        SortResult result = this.planner.plan(List.of(added), List.of(live), _ -> false);

        assertEquals(new SortResult(List.of(added), List.of()), result);
    }

    @Test
    void keepsTheSortFailuresOfNewPluginsOnly() {
        PluginCandidate live = PluginCandidates.candidate();
        PluginCandidate added = PluginCandidates.candidate("Added");
        LoadFailure mine = new LoadFailure("Added", "circular required dependency");
        LoadFailure other = new LoadFailure("Live", "circular required dependency");
        NameKeys.lowerCase(this.keys);
        when(this.sorter.sort(List.of(live, added))).thenReturn(new SortResult(List.of(), List.of(mine, other)));

        SortResult result = this.planner.plan(List.of(added), List.of(live), _ -> false);

        assertEquals(List.of(mine), result.failures());
    }

    @Test
    void refusesAPluginWhoseNameIsTaken() {
        PluginCandidate added = PluginCandidates.candidate("Added");
        when(this.sorter.sort(List.of())).thenReturn(new SortResult(List.of(), List.of()));

        SortResult result = this.planner.plan(List.of(added), List.of(), _ -> true);

        assertEquals(List.of(new LoadFailure("Added", "a plugin with this name is already loaded")),
                result.failures());
    }

    @Test
    void refusesAPaperPlugin() {
        PluginCandidate paper = new PluginCandidate(this.archive,
                new Descriptor(DescriptorKind.PAPER, this.meta, List.of(), false));
        when(this.meta.getName()).thenReturn("Modern");
        when(this.sorter.sort(List.of())).thenReturn(new SortResult(List.of(), List.of()));

        SortResult result = this.planner.plan(List.of(paper), List.of(), _ -> false);

        assertEquals(List.of(new LoadFailure("Modern", "Paper plugins can only be loaded at startup")),
                result.failures());
    }
}
