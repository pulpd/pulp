package dev.pulpd.pulp.impl.plugin.late.plan;

import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.LoadOrderSorter;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.key.LowerCaseNameKey;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;

import java.util.*;
import java.util.function.Predicate;

/**
 * Plans late loading by sorting the new plugins together with the live ones.
 *
 * <p>A plugin with a {@code paper-plugin.yml} and a plugin whose name is taken are refused.
 */
public final class SortingLoadPlanner implements LoadPlanner {

    private final LoadOrderSorter sorter;
    private final NameKey keys;

    /**
     * Creates a planner that tells plugins apart by their name in lower case.
     *
     * @param sorter orders plugins by their dependencies
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public SortingLoadPlanner(LoadOrderSorter sorter) {
        this(sorter, new LowerCaseNameKey());
    }

    /**
     * Creates a planner with every dependency injected.
     *
     * @param sorter orders plugins by their dependencies
     * @param keys turns plugin names into comparable keys
     */
    SortingLoadPlanner(LoadOrderSorter sorter, NameKey keys) {
        this.sorter = sorter;
        this.keys = keys;
    }

    @Override
    public List<String> missing(PluginCandidate candidate, Collection<PluginCandidate> live) {
        Set<String> present = keysOf(live);
        return candidate.descriptor().dependencies().stream()
                .filter(dependency -> dependency.required() && !present.contains(this.keys.of(dependency.name())))
                .map(Dependency::name)
                .toList();
    }

    @Override
    public SortResult plan(List<PluginCandidate> incoming, Collection<PluginCandidate> live, Predicate<String> known) {
        List<PluginCandidate> accepted = new ArrayList<>();
        List<LoadFailure> failures = new ArrayList<>();
        for (PluginCandidate candidate : incoming) {
            if (candidate.descriptor().kind() == DescriptorKind.PAPER)
                failures.add(new LoadFailure(candidate.name(), "Paper plugins can only be loaded at startup"));
            else if (known.test(candidate.name()))
                failures.add(new LoadFailure(candidate.name(), "a plugin with this name is already loaded"));
            else accepted.add(candidate);
        }
        List<PluginCandidate> all = new ArrayList<>(live);
        all.addAll(accepted);
        SortResult sorted = this.sorter.sort(all);
        Set<String> names = keysOf(accepted);
        sorted.failures().stream()
                .filter(failure -> names.contains(this.keys.of(failure.plugin())))
                .forEach(failures::add);
        return new SortResult(sorted.order().stream().filter(accepted::contains).toList(), failures);
    }

    private Set<String> keysOf(Collection<PluginCandidate> candidates) {
        Set<String> found = new HashSet<>();
        candidates.forEach(candidate -> found.add(this.keys.of(candidate.name())));
        return found;
    }
}
