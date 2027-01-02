package dev.pulpd.pulp.impl.plugin.lifecycle;

import dev.pulpd.pulp.impl.plugin.declaration.PluginDeclarations;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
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
    private PluginDeclarations declarations;

    @Mock
    private Logger logger;

    @Mock
    private NameKey keys;

    private DefaultPluginLifecycle lifecycle;

    @BeforeEach
    void setUp() {
        this.lifecycle = new DefaultPluginLifecycle(this.discovery, this.factory, this.transitions, this.states,
                this.dependents, this.retirement, this.declarations, this.keys, this.logger);
    }

    private void discovered(ManagedPlugin... plugins) throws Exception {
        List<PluginCandidate> order = Arrays.stream(plugins)
                .map(ManagedPlugin::candidate).toList();
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        NameKeys.lowerCase(this.keys);
        for (ManagedPlugin plugin : plugins)
            when(this.factory.create(plugin.candidate())).thenReturn(plugin);
    }

    private void loaded(ManagedPlugin... plugins) throws Exception {
        discovered(plugins);
        this.lifecycle.loadAll();
    }

    @Test
    void loadsEveryPluginInTheSortedOrder() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        discovered(core, shop);

        this.lifecycle.loadAll();

        InOrder order = inOrder(this.factory);
        order.verify(this.factory).create(core.candidate());
        order.verify(this.factory).create(shop.candidate());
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
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        ManagedPlugin map = ManagedPlugins.managed("Map");
        InvalidPluginException failure = new InvalidPluginException("no main class");
        List<PluginCandidate> order = List.of(core.candidate(),
                shop.candidate(), map.candidate());
        NameKeys.lowerCase(this.keys);
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        when(this.factory.create(core.candidate())).thenThrow(failure);
        when(this.factory.create(map.candidate())).thenReturn(map);
        when(this.dependents.find(core.candidate(), order, List.of())).thenReturn(Set.of("Shop"));

        this.lifecycle.loadAll();

        verify(this.logger).error("Could not load {}", "Core", failure);
        verify(this.logger).error("Could not load {}: it requires {}, which could not be loaded", "Shop", "Core");
        verify(this.factory, never()).create(shop.candidate());
        verify(this.factory).create(map.candidate());
    }

    @Test
    void keepsLoadingAfterAPluginThrowsAnUncheckedException() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        List<PluginCandidate> order = List.of(core.candidate(),
                shop.candidate());
        NameKeys.lowerCase(this.keys);
        when(this.discovery.discover()).thenReturn(new SortResult(order, List.of()));
        when(this.factory.create(core.candidate())).thenThrow(new IllegalStateException("download failed"));
        when(this.factory.create(shop.candidate())).thenReturn(shop);
        when(this.dependents.find(core.candidate(), order, List.of())).thenReturn(Set.of());

        this.lifecycle.loadAll();

        verify(this.factory).create(shop.candidate());
    }

    @Test
    void enablesTheStartupPluginsInLoadOrderAndLeavesPostWorldOnesForLater() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        ManagedPlugin map = ManagedPlugins.managed("Map");
        loaded(core, shop, map);
        when(core.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.STARTUP);
        when(shop.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.STARTUP);
        when(map.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.POSTWORLD);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.states.of(shop)).thenReturn(PluginState.LOADED);
        when(this.states.of(map)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(any())).thenReturn(true);

        this.lifecycle.enableAll();

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).enable(core);
        order.verify(this.transitions).enable(shop);
        verify(this.transitions, never()).enable(map);
    }

    @Test
    void enablesThePostWorldPluginsWhenAsked() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin map = ManagedPlugins.managed("Map");
        loaded(core, map);
        when(core.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.STARTUP);
        when(map.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.POSTWORLD);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.states.of(map)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(map)).thenReturn(true);

        this.lifecycle.enablePostWorld();

        verify(this.transitions).enable(map);
        verify(this.transitions, never()).enable(core);
    }

    @Test
    void skipsPluginsThatAreNotLoadedWhenEnablingAll() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        loaded(core, shop);
        when(shop.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.STARTUP);
        when(this.states.of(core)).thenReturn(PluginState.FAILED);
        when(this.states.of(shop)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(shop)).thenReturn(true);

        this.lifecycle.enableAll();

        verify(this.transitions, never()).enable(core);
    }

    @Test
    void failsAPluginThatDoesNotEnableAfterRetiringTheOnesThatNeedIt() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        loaded(core, shop);
        when(core.candidate().descriptor().meta().getLoadOrder()).thenReturn(PluginLoadOrder.STARTUP);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(core)).thenReturn(false);
        when(this.states.of(shop)).thenReturn(PluginState.ENABLED);

        this.lifecycle.enableAll();

        InOrder order = inOrder(this.retirement, this.transitions);
        order.verify(this.retirement).retire(core, List.of(shop, core));
        order.verify(this.transitions).fail(core);
    }

    @Test
    void disablesEnabledAndLoadedPluginsInReverseLoadOrder() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        ManagedPlugin map = ManagedPlugins.managed("Map");
        loaded(core, shop, map);
        when(this.states.of(core)).thenReturn(PluginState.ENABLED);
        when(this.states.of(shop)).thenReturn(PluginState.FAILED);
        when(this.states.of(map)).thenReturn(PluginState.LOADED);

        this.lifecycle.disableAll();

        InOrder order = inOrder(this.transitions);
        order.verify(this.transitions).disable(map);
        order.verify(this.transitions).disable(core);
        verify(this.transitions, never()).disable(shop);
    }

    @Test
    void enablesOnePluginByNameIgnoringCase() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(core)).thenReturn(true);

        boolean enabled = this.lifecycle.enable("CORE");

        assertTrue(enabled);
    }

    @Test
    void reportsFalseWhenEnablingAnUnknownPlugin() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);

        boolean enabled = this.lifecycle.enable("unknown");

        assertFalse(enabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenEnablingAPluginThatIsNotLoaded() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.ENABLED);

        boolean enabled = this.lifecycle.enable("Core");

        assertFalse(enabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenAPluginEnabledByNameFails() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.LOADED);
        when(this.transitions.enable(core)).thenReturn(false);

        boolean enabled = this.lifecycle.enable("Core");

        assertFalse(enabled);
        verify(this.retirement).retire(core, List.of(core));
        verify(this.transitions).fail(core);
    }

    @Test
    void disablesOnePluginAfterThePluginsThatNeedIt() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        loaded(core, shop);
        when(this.states.of(core)).thenReturn(PluginState.ENABLED);
        when(this.states.of(shop)).thenReturn(PluginState.ENABLED);

        boolean disabled = this.lifecycle.disable("Core");

        assertTrue(disabled);
        InOrder order = inOrder(this.retirement, this.transitions);
        order.verify(this.retirement).retire(core, List.of(shop, core));
        order.verify(this.transitions).disable(core);
    }

    @Test
    void reportsFalseWhenDisablingAnUnknownPlugin() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);

        boolean disabled = this.lifecycle.disable("Unknown");

        assertFalse(disabled);
        verifyNoInteractions(this.transitions);
    }

    @Test
    void reportsFalseWhenDisablingAPluginThatIsAlreadyGone() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        loaded(core);
        when(this.states.of(core)).thenReturn(PluginState.FAILED);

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

    @Test
    void returnsThePluginItLoadedOnItsOwn() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        NameKeys.lowerCase(this.keys);
        when(this.factory.create(demo.candidate())).thenReturn(demo);

        JavaPlugin loaded = this.lifecycle.load(demo.candidate());

        assertSame(demo.plugin(), loaded);
    }

    @Test
    void knowsAPluginItLoaded() throws Exception {
        loaded(ManagedPlugins.managed("Demo"));

        boolean known = this.lifecycle.isKnown("demo");

        assertTrue(known);
    }

    @Test
    void doesNotKnowAPluginItNeverLoaded() {
        NameKeys.lowerCase(this.keys);

        boolean known = this.lifecycle.isKnown("Demo");

        assertFalse(known);
    }

    @Test
    void listsAnEnabledPluginAsLive() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);
        when(this.states.of(demo)).thenReturn(PluginState.ENABLED);

        List<PluginCandidate> live = this.lifecycle.live();

        assertEquals(List.of(demo.candidate()), live);
    }

    @Test
    void leavesADisabledPluginOutOfTheLiveOnes() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);
        when(this.states.of(demo)).thenReturn(PluginState.DISABLED);

        List<PluginCandidate> live = this.lifecycle.live();

        assertEquals(List.of(), live);
    }

    @Test
    void doesNotLoadAgainAPluginThatIsAlreadyKnown() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);

        this.lifecycle.loadAll();

        verify(this.factory).create(demo.candidate());
    }

    @Test
    void disablesEveryPluginWhenCleared() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);
        when(this.states.of(demo)).thenReturn(PluginState.ENABLED);

        this.lifecycle.clear();

        verify(this.transitions).disable(demo);
    }

    @Test
    void forgetsTheStatesWhenCleared() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);
        when(this.states.of(demo)).thenReturn(PluginState.DISABLED);

        this.lifecycle.clear();

        verify(this.states).clear();
    }

    @Test
    void forgetsThePluginsWhenCleared() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);
        when(this.states.of(demo)).thenReturn(PluginState.DISABLED);
        this.lifecycle.clear();

        boolean known = this.lifecycle.isKnown("Demo");

        assertFalse(known);
    }

    @Test
    void declaresEveryPluginBeforeTheFirstOneLoads() throws Exception {
        ManagedPlugin core = ManagedPlugins.managed("Core");
        ManagedPlugin shop = ManagedPlugins.managed("Shop");
        discovered(core, shop);

        this.lifecycle.loadAll();

        InOrder order = inOrder(this.declarations, this.factory);
        order.verify(this.declarations).declare(List.of(core.candidate(), shop.candidate()));
        order.verify(this.factory).create(core.candidate());
    }

    @Test
    void doesNotDeclareAKnownPluginAgain() throws Exception {
        ManagedPlugin demo = ManagedPlugins.managed("Demo");
        loaded(demo);

        this.lifecycle.loadAll();

        InOrder order = inOrder(this.declarations);
        order.verify(this.declarations).declare(List.of(demo.candidate()));
        order.verify(this.declarations).declare(List.of());
    }

    @Test
    void forgetsTheDeclarationsWhenCleared() {
        this.lifecycle.clear();

        verify(this.declarations).clear();
    }
}
