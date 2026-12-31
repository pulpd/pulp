package dev.pulpd.pulp.impl.plugin.lifecycle.retire;

import dev.pulpd.pulp.impl.plugin.lifecycle.dependents.DependentFinder;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import dev.pulpd.pulp.impl.plugin.lifecycle.transition.PluginTransitions;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import org.slf4j.Logger;

import java.util.List;
import java.util.Set;

/**
 * Disables each enabled dependent of a plugin that is going away, and fails each dependent that is
 * only loaded.
 */
public final class StatefulDependentRetirement implements DependentRetirement {

    private final DependentFinder dependents;
    private final PluginTransitions transitions;
    private final PluginStates states;
    private final Logger logger;

    /**
     * Creates a retirement.
     *
     * @param dependents finds the plugins that depend on the plugin that is going
     * @param transitions disables or fails each dependent
     * @param states tells whether a dependent is enabled
     * @param logger where each retired dependent is logged
     */
    public StatefulDependentRetirement(DependentFinder dependents, PluginTransitions transitions,
                                       PluginStates states, Logger logger) {
        this.dependents = dependents;
        this.transitions = transitions;
        this.states = states;
        this.logger = logger;
    }

    @Override
    public void retire(ManagedPlugin gone, List<ManagedPlugin> live) {
        List<PluginCandidate> enabled = live.stream().filter(this::isEnabled).map(ManagedPlugin::candidate).toList();
        Set<String> names = this.dependents.find(gone.candidate(), live.stream().map(ManagedPlugin::candidate).toList(),
                enabled);
        for (ManagedPlugin dependent : live)
            if (names.contains(dependent.name())) retire(dependent, gone);
    }

    /**
     * Disables an enabled dependent, or fails one that was not enabled yet.
     *
     * @param dependent the plugin that uses the other
     * @param gone the plugin going away
     */
    private void retire(ManagedPlugin dependent, ManagedPlugin gone) {
        if (isEnabled(dependent)) {
            this.logger.warn("Disabling {} because {}, which it uses, is going away", dependent.name(), gone.name());
            this.transitions.disable(dependent);
        } else {
            this.logger.error("Could not enable {} as it requires {} which is going away", dependent.name(),
                    gone.name());
            this.transitions.fail(dependent);
        }
    }

    private boolean isEnabled(ManagedPlugin plugin) {
        return this.states.of(plugin) == PluginState.ENABLED;
    }
}
