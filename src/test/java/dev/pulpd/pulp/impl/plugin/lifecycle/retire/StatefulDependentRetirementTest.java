package dev.pulpd.pulp.impl.plugin.lifecycle.retire;

import dev.pulpd.pulp.impl.plugin.lifecycle.dependents.DependentFinder;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import dev.pulpd.pulp.impl.plugin.lifecycle.transition.PluginTransitions;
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

    private final ManagedPlugin core = ManagedPlugins.managed("Core");
    private final ManagedPlugin shop = ManagedPlugins.managed("Shop");
    private final ManagedPlugin bank = ManagedPlugins.managed("Bank");
    private final ManagedPlugin other = ManagedPlugins.managed("Other");

    private StatefulDependentRetirement retirement;

    @BeforeEach
    void setUp() {
        this.retirement = new StatefulDependentRetirement(this.dependents, this.transitions, this.states, this.logger);
    }

    @Test
    void disablesEnabledDependentsAndFailsLoadedOnesInTheGivenOrder() {
        List<ManagedPlugin> live = List.of(this.bank, this.shop, this.other);
        when(this.states.of(this.shop)).thenReturn(PluginState.ENABLED);
        when(this.states.of(this.bank)).thenReturn(PluginState.LOADED);
        when(this.states.of(this.other)).thenReturn(PluginState.ENABLED);
        when(this.dependents.find(this.core.candidate(),
                List.of(this.bank.candidate(), this.shop.candidate(), this.other.candidate()),
                List.of(this.shop.candidate(), this.other.candidate()))).thenReturn(Set.of("Shop", "Bank"));

        this.retirement.retire(this.core, live);

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).fail(this.bank);
        order.verify(this.transitions).disable(this.shop);
        verify(this.transitions, never()).disable(this.other);
        verify(this.logger).warn("Disabling {} because {}, which it uses, is going away", "Shop", "Core");
        verify(this.logger).error("Could not enable {} as it requires {} which is going away", "Bank", "Core");
    }
    @Test
    void doesNothingWhenNoPluginDependsOnTheOneThatIsGoing() {
        when(this.states.of(this.other)).thenReturn(PluginState.LOADED);
        when(this.dependents.find(this.core.candidate(), List.of(this.other.candidate()), List.of()))
                .thenReturn(Set.of());

        this.retirement.retire(this.core, List.of(this.other));

        verifyNoInteractions(this.transitions);
    }
}
