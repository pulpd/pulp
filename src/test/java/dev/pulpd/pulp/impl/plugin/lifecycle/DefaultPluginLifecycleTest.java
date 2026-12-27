package dev.pulpd.pulp.impl.plugin.lifecycle;

import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import dev.pulpd.pulp.impl.plugin.lifecycle.dependents.DependentFinder;
import dev.pulpd.pulp.impl.plugin.lifecycle.discovery.PluginDiscovery;
import dev.pulpd.pulp.impl.plugin.lifecycle.fixture.ManagedPlugins;
import dev.pulpd.pulp.impl.plugin.lifecycle.load.ManagedPluginFactory;
import dev.pulpd.pulp.impl.plugin.lifecycle.retire.DependentRetirement;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.ManagedPlugin;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginState;
import dev.pulpd.pulp.impl.plugin.lifecycle.state.PluginStates;
import dev.pulpd.pulp.impl.plugin.lifecycle.transition.PluginTransitions;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.PluginLoadOrder;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultPluginLifecycleTest {

    @Mock
    private PluginDiscovery discovery;

    @Mock
    private ManagedPluginFactory factory;

    @Mock
    private PluginTransitions transitions;

    @Mock
    private PluginStates states;

    @Mock
    private DependentFinder dependents;

    @Mock
    private DependentRetirement retirement;

    @Mock
    private Logger logger;

    private final ManagedPlugin core = ManagedPlugins.managed("Core");

    private final ManagedPlugin shop = ManagedPlugins.managed("Shop");

    private final ManagedPlugin map = ManagedPlugins.managed(
            PluginCandidates.candidate("Map"), PluginLoadOrder.POSTWORLD);

    private DefaultPluginLifecycle lifecycle;

    @BeforeEach
    void setUp() {
        this.lifecycle = new DefaultPluginLifecycle(this.discovery, this.factory, this.transitions, this.states,
                this.dependents, this.retirement, NameKeys.lowerCase(), this.logger);
        lenient().when(this.states.of(any())).thenReturn(PluginState.LOADED);
    }

    private void loaded(ManagedPlugin... plugins) throws Exception {
        List<PluginCandidate> order = Arrays.stream(plugins)
                .map(ManagedPlugin::candidate).toList();
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        for (ManagedPlugin plugin : plugins)
            when(this.factory.create(plugin.candidate())).thenReturn(plugin);
        this.lifecycle.loadAll();
    }

    @Test
    void loadsEveryPluginInTheSortedOrder() throws Exception {
        when(this.discovery.discover()).thenReturn(
                new SortResult(List.of(this.core.candidate(), this.shop.candidate()), List.of()));
        when(this.factory.create(this.core.candidate())).thenReturn(this.core);
        when(this.factory.create(this.shop.candidate())).thenReturn(this.shop);

        this.lifecycle.loadAll();

        InOrder order = inOrder(this.factory);
        order.verify(this.factory).create(this.core.candidate());
        order.verify(this.factory).create(this.shop.candidate());
    }

    @Test
    void logsThePluginsTheSorterCouldNotOrder() throws Exception {
        when(this.discovery.discover()).thenReturn(
                new SortResult(List.of(), List.of(new LoadFailure("Shop", "missing required dependency Core"))));

        this.lifecycle.loadAll();

        verify(this.logger).error("Could not load {}: {}", "Shop", "missing required dependency Core");
        verifyNoInteractions(this.factory);
    }

    @Test
    void logsAndStopsWhenThePluginsCannotBeListed() throws Exception {
        IOException failure = new IOException("unreadable");
        when(this.discovery.discover()).thenThrow(failure);

        this.lifecycle.loadAll();

        verify(this.logger).error("Could not look for plugins", failure);
        verifyNoInteractions(this.factory);
    }

    @Test
    void skipsThePluginsThatRequireAPluginThatFailedToLoad() throws Exception {
        InvalidPluginException failure = new InvalidPluginException("no main class");
        List<PluginCandidate> order = List.of(this.core.candidate(),
                this.shop.candidate(), this.map.candidate());
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        when(this.factory.create(this.core.candidate())).thenThrow(failure);
        when(this.factory.create(this.map.candidate())).thenReturn(this.map);
        when(this.dependents.find(this.core.candidate(), order, List.of())).thenReturn(Set.of("Shop"));

        this.lifecycle.loadAll();

        verify(this.logger).error("Could not load {}", "Core", failure);
        verify(this.logger).error("Could not load {}: it requires {}, which could not be loaded", "Shop", "Core");
        verify(this.factory, never()).create(this.shop.candidate());
        verify(this.factory).create(this.map.candidate());
    }

    @Test
    void keepsLoadingAfterAPluginThrowsAnUncheckedException() throws Exception {
        List<PluginCandidate> order = List.of(this.core.candidate(),
                this.shop.candidate());
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        when(this.factory.create(this.core.candidate())).thenThrow(new IllegalStateException("download failed"));
        when(this.factory.create(this.shop.candidate())).thenReturn(this.shop);
        when(this.dependents.find(this.core.candidate(), order, List.of())).thenReturn(Set.of());

        this.lifecycle.loadAll();

        verify(this.factory).create(this.shop.candidate());
    }

    @Test
    void enablesTheStartupPluginsInLoadOrderAndLeavesPostWorldOnesForLater() throws Exception {
        loaded(this.core, this.shop, this.map);
        when(this.transitions.enable(any())).thenReturn(true);

        this.lifecycle.enableAll();

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).enable(this.core);
        order.verify(this.transitions).enable(this.shop);
        verify(this.transitions, never()).enable(this.map);
    }

    @Test
    void enablesThePostWorldPluginsWhenAsked() throws Exception {
        loaded(this.core, this.map);
        when(this.transitions.enable(this.map)).thenReturn(true);

        this.lifecycle.enablePostWorld();

        verify(this.transitions).enable(this.map);
        verify(this.transitions, never()).enable(this.core);
    }

    @Test
    void skipsPluginsThatAreNotLoadedWhenEnablingAll() throws Exception {
        loaded(this.core, this.shop);
        when(this.states.of(this.core)).thenReturn(PluginState.FAILED);
        when(this.transitions.enable(this.shop)).thenReturn(true);

        this.lifecycle.enableAll();

        verify(this.transitions, never()).enable(this.core);
    }

    @Test
    void failsAPluginThatDoesNotEnableAfterRetiringTheOnesThatNeedIt() throws Exception {
        loaded(this.core, this.shop);
        when(this.transitions.enable(this.core)).thenReturn(false);
        when(this.states.of(this.shop)).thenReturn(PluginState.ENABLED);

        this.lifecycle.enableAll();

        InOrder order = inOrder(this.retirement, this.transitions);
        order.verify(this.retirement).retire(this.core, List.of(this.shop, this.core));
        order.verify(this.transitions).fail(this.core);
    }

    @Test
    void disablesEnabledAndLoadedPluginsInReverseLoadOrder() throws Exception {
        loaded(this.core, this.shop, this.map);
        when(this.states.of(this.core)).thenReturn(PluginState.ENABLED);
        when(this.states.of(this.shop)).thenReturn(PluginState.FAILED);

        this.lifecycle.disableAll();

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).disable(this.map);
        order.verify(this.transitions).disable(this.core);
        verify(this.transitions, never()).disable(this.shop);
    }

    @Test
    void enablesOnePluginByNameIgnoringCase() throws Exception {
        loaded(this.core);
        when(this.transitions.enable(this.core)).thenReturn(true);

        boolean enabled = this.lifecycle.enable("CORE");

        assertTrue(enabled);
    }

    @Test
    void reportsFalseWhenEnablingAnUnknownPlugin() throws Exception {
        loaded(this.core);

        boolean enabled = this.lifecycle.enable("unknown");

        assertFalse(enabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenEnablingAPluginThatIsNotLoaded() throws Exception {
        loaded(this.core);
        when(this.states.of(this.core)).thenReturn(PluginState.ENABLED);

        boolean enabled = this.lifecycle.enable("Core");

        assertFalse(enabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenAPluginEnabledByNameFails() throws Exception {
        loaded(this.core);
        when(this.transitions.enable(this.core)).thenReturn(false);

        boolean enabled = this.lifecycle.enable("Core");

        assertFalse(enabled);
        verify(this.retirement).retire(this.core, List.of(this.core));
        verify(this.transitions).fail(this.core);
    }

    @Test
    void disablesOnePluginAfterThePluginsThatNeedIt() throws Exception {
        loaded(this.core, this.shop);
        when(this.states.of(this.core)).thenReturn(PluginState.ENABLED);
        when(this.states.of(this.shop)).thenReturn(PluginState.ENABLED);

        boolean disabled = this.lifecycle.disable("Core");

        assertTrue(disabled);
        InOrder order = inOrder(this.retirement, this.transitions);
        order.verify(this.retirement).retire(this.core, List.of(this.shop, this.core));
        order.verify(this.transitions).disable(this.core);
    }

    @Test
    void reportsFalseWhenDisablingAnUnknownPlugin() throws Exception {
        loaded(this.core);

        boolean disabled = this.lifecycle.disable("Unknown");

        assertFalse(disabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenDisablingAPluginThatIsAlreadyGone() throws Exception {
        loaded(this.core);
        when(this.states.of(this.core)).thenReturn(PluginState.FAILED);

        boolean disabled = this.lifecycle.disable("Core");

        assertFalse(disabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void listsTheLoadedPluginsInLoadOrderWithoutTheFailedOnes() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        ManagedPlugin map = ManagedPlugins.managed("Map");
        loaded(core, shop, map);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.states.of(shop)).thenReturn(PluginState.FAILED);
        when(this.states.of(map)).thenReturn(PluginState.DISABLED);

        List<JavaPlugin> listed = this.lifecycle.plugins();

        assertEquals(List.of(core.plugin(), map.plugin()), listed);
    }

    @Test
    void findsALoadedPluginByNameIgnoringCase() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);

        Optional<JavaPlugin> found = this.lifecycle.plugin("CORE");

        assertSame(core.plugin(), found.orElseThrow());
    }

    @Test
    void findsNothingForAnUnknownPlugin() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);

        Optional<JavaPlugin> found = this.lifecycle.plugin("Nope");

        assertTrue(found.isEmpty());
    }

    @Test
    void findsNothingForAFailedPlugin() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.FAILED);

        Optional<JavaPlugin> found = this.lifecycle.plugin("Core");

        assertTrue(found.isEmpty());
    }
}
