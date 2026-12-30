package dev.pulpd.pulp.impl.plugin.lifecycle.transition;

import dev.pulpd.pulp.impl.plugin.lifecycle.call.PluginCall;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import dev.pulpd.pulp.impl.plugin.lifecycle.listener.PluginLifecycleListener;
import dev.pulpd.pulp.impl.plugin.lifecycle.release.PluginRelease;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleasingPluginTransitionsTest {

    @Mock
    private PluginCall enableCall;

    @Mock
    private PluginCall disableCall;

    @Mock
    private PluginRelease release;

    @Mock
    private PluginStates states;

    @Mock
    private PluginLifecycleListener listener;

    @Mock
    private Logger logger;

    private ManagedPlugin plugin;

    private ReleasingPluginTransitions transitions;

    @BeforeEach
    void setUp() {
        this.plugin = ManagedPlugins.managed(PluginCandidates.candidate());
        this.transitions = new ReleasingPluginTransitions(this.enableCall, this.disableCall, this.release,
                this.states, this.listener, this.logger);
    }

    @Test
    void enablesAPluginMarksItEnabledAndTellsTheListener() {
        boolean enabled = this.transitions.enable(this.plugin);

        assertTrue(enabled);
        InOrder order = inOrder(this.enableCall, this.states, this.listener);
        order.verify(this.enableCall).run(this.plugin.plugin());
        order.verify(this.states).set(this.plugin, PluginState.ENABLED);
        order.verify(this.listener).enabled(this.plugin.plugin());
    }

    @Test
    void marksAPluginFailedWhenItsEnableStepThrowsAndDisablesItAgain() {
        when(this.plugin.candidate().descriptor().meta().getName()).thenReturn("Shop");
        IllegalStateException failure = new IllegalStateException("onEnable failed");
        doThrow(failure).when(this.enableCall).run(this.plugin.plugin());

        boolean enabled = this.transitions.enable(this.plugin);

        assertFalse(enabled);
        verify(this.logger).error("Error occurred while enabling {} (is it up to date?)", "Shop", failure);
        InOrder order = inOrder(this.listener, this.disableCall, this.states);
        order.verify(this.listener).disabling(this.plugin.plugin());
        order.verify(this.disableCall).run(this.plugin.plugin());
        order.verify(this.states).set(this.plugin, PluginState.FAILED);
        order.verify(this.listener).disabled(this.plugin.plugin());
        verify(this.listener, never()).enabled(this.plugin.plugin());
        verifyNoInteractions(this.release);
    }

    @Test
    void treatsAMissingClassWhileEnablingAsAFailure() {
        when(this.plugin.candidate().descriptor().meta().getName()).thenReturn("Shop");
        doThrow(new NoClassDefFoundError("com/other/Api")).when(this.enableCall).run(this.plugin.plugin());

        boolean enabled = this.transitions.enable(this.plugin);

        assertFalse(enabled);
        verify(this.states).set(this.plugin, PluginState.FAILED);
    }

    @Test
    void stillMarksAPluginFailedWhenDisablingItAfterAFailedEnableThrows() {
        when(this.plugin.candidate().descriptor().meta().getName()).thenReturn("Shop");
        doThrow(new IllegalStateException("enable")).when(this.enableCall).run(this.plugin.plugin());
        IllegalStateException second = new IllegalStateException("disable");
        doThrow(second).when(this.disableCall).run(this.plugin.plugin());

        boolean enabled = this.transitions.enable(this.plugin);

        assertFalse(enabled);
        verify(this.logger).error("Error occurred while disabling {} (is it up to date?)", "Shop", second);
        verify(this.states).set(this.plugin, PluginState.FAILED);
    }

    @Test
    void disablesAnEnabledPluginInOrderAndThenReleasesItsLoader() {
        when(this.states.of(this.plugin)).thenReturn(PluginState.ENABLED);

        this.transitions.disable(this.plugin);

        InOrder order = inOrder(this.listener, this.disableCall, this.states, this.release);
        order.verify(this.listener).disabling(this.plugin.plugin());
        order.verify(this.disableCall).run(this.plugin.plugin());
        order.verify(this.states).set(this.plugin, PluginState.DISABLED);
        order.verify(this.listener).disabled(this.plugin.plugin());
        order.verify(this.release).release(this.plugin.loader());
    }

    @Test
    void keepsDisablingWhenTheDisableStepThrows() {
        when(this.plugin.candidate().descriptor().meta().getName()).thenReturn("Shop");
        when(this.states.of(this.plugin)).thenReturn(PluginState.ENABLED);
        IllegalStateException failure = new IllegalStateException("onDisable failed");
        doThrow(failure).when(this.disableCall).run(this.plugin.plugin());

        this.transitions.disable(this.plugin);

        verify(this.logger).error("Error occurred while disabling {} (is it up to date?)", "Shop", failure);
        verify(this.listener).disabled(this.plugin.plugin());
        verify(this.release).release(this.plugin.loader());
    }

    @Test
    void onlyReleasesAPluginThatWasNeverEnabled() {
        when(this.states.of(this.plugin)).thenReturn(PluginState.LOADED);

        this.transitions.disable(this.plugin);

        verify(this.states).set(this.plugin, PluginState.DISABLED);
        verify(this.release).release(this.plugin.loader());
        verifyNoInteractions(this.listener, this.disableCall);
    }

    @Test
    void failsAPluginByMarkingItAndReleasingItsLoader() {
        this.transitions.fail(this.plugin);

        InOrder order = inOrder(this.states, this.release);
        order.verify(this.states).set(this.plugin, PluginState.FAILED);
        order.verify(this.release).release(this.plugin.loader());
    }
}
