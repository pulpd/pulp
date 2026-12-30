package dev.pulpd.pulp.impl.plugin.lifecycle.retire;

import dev.pulpd.pulp.impl.plugin.lifecycle.dependents.DependentFinder;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import dev.pulpd.pulp.impl.plugin.lifecycle.transition.PluginTransitions;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatefulDependentRetirementTest {

    @Mock
    private DependentFinder dependents;

    @Mock
    private PluginTransitions transitions;

    @Mock
    private PluginStates states;

    @Mock
    private Logger logger;

    private StatefulDependentRetirement retirement;

    @BeforeEach
    void setUp() {
        this.retirement = new StatefulDependentRetirement(this.dependents, this.transitions, this.states, this.logger);
    }

    @Test
    void disablesEnabledDependentsAndFailsLoadedOnesInTheGivenOrder() {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        ManagedPlugin bank = ManagedPlugins.managed("Bank");
        ManagedPlugin other = ManagedPlugins.managed("Other");
        List<ManagedPlugin> live = List.of(bank, shop, other);
        when(this.states.of(shop)).thenReturn(PluginState.ENABLED);
        when(this.states.of(bank)).thenReturn(PluginState.LOADED);
        when(this.states.of(other)).thenReturn(PluginState.ENABLED);
        when(this.dependents.find(core.candidate(),
                List.of(bank.candidate(), shop.candidate(), other.candidate()),
                List.of(shop.candidate(), other.candidate()))).thenReturn(Set.of("Shop", "Bank"));

        this.retirement.retire(core, live);

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).fail(bank);
        order.verify(this.transitions).disable(shop);
        verify(this.transitions, never()).disable(other);
        verify(this.logger).warn("Disabling {} because {}, which it uses, is going away", "Shop", "Core");
        verify(this.logger).error("Could not enable {} as it requires {} which is going away", "Bank", "Core");
    }

    @Test
    void doesNothingWhenNoPluginDependsOnTheOneThatIsGoing() {
        ManagedPlugin core = ManagedPlugins.managed(PluginCandidates.candidate());
        ManagedPlugin other = ManagedPlugins.managed("Other");
        when(this.states.of(other)).thenReturn(PluginState.LOADED);
        when(this.dependents.find(core.candidate(), List.of(other.candidate()), List.of())).thenReturn(Set.of());

        this.retirement.retire(core, List.of(other));

        verifyNoInteractions(this.transitions);
    }
}
