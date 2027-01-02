package dev.pulpd.pulp.impl.plugin.lifecycle;

import dev.pulpd.pulp.impl.plugin.declaration.PluginDeclarations;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.lifecycle.dependents.DependentFinder;
import dev.pulpd.pulp.impl.plugin.lifecycle.discovery.PluginDiscovery;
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
import org.slf4j.Logger;

import java.io.IOException;
import java.util.*;

/**
 * Orders the loading, enabling and disabling of plugins. Decides which loads first and which must
 * go with a plugin that fails.
 *
 * <p>A plugin's class loader is only closed after its dependents have been retired so that no
 * plugin loses classes it still needs.
 *
 * <p>Not thread safe: callers must use it from the server thread only.
 */
public final class DefaultPluginLifecycle implements PluginLifecycle {

    private final PluginDiscovery discovery;
    private final ManagedPluginFactory factory;
    private final PluginTransitions transitions;
    private final PluginStates states;
    private final PluginDeclarations declarations;
    private final DependentFinder dependents;
    private final DependentRetirement retirement;
    private final NameKey keys;
    private final Logger logger;
    private volatile Map<String, ManagedPlugin> plugins = new LinkedHashMap<>();

    /**
     * Creates a lifecycle.
     *
     * @param discovery finds the plugins and sorts them
     * @param factory loads one plugin
     * @param transitions enables, disables and fails one plugin
     * @param states remembers each plugin's state
     * @param dependents finds the plugins that require another plugin
     * @param retirement deals with the dependents of a plugin before its class loader is closed
     * @param declarations records what each plugin accepted for loading declares
     * @param keys turns plugin names into map keys
     * @param logger where load failures are logged
     */
    public DefaultPluginLifecycle(PluginDiscovery discovery, ManagedPluginFactory factory,
                                  PluginTransitions transitions, PluginStates states, DependentFinder dependents,
                                  DependentRetirement retirement, PluginDeclarations declarations, NameKey keys,
                                  Logger logger) {
        this.discovery = discovery;
        this.factory = factory;
        this.transitions = transitions;
        this.states = states;
        this.dependents = dependents;
        this.retirement = retirement;
        this.declarations = declarations;
        this.keys = keys;
        this.logger = logger;
    }

    @Override
    public void loadAll() {
        SortResult sorted;
        try {
            sorted = this.discovery.discover();
        } catch (IOException e) {
            this.logger.error("Could not look for plugins", e);
            return;
        }
        for (LoadFailure failure : sorted.failures())
            this.logger.error("Could not load {}: {}", failure.plugin(), failure.reason());
        this.declarations.declare(sorted.order().stream().filter(candidate -> !isKnown(candidate.name())).toList());
        Set<String> skipped = new HashSet<>();
        for (PluginCandidate candidate : sorted.order())
            if (!skipped.contains(this.keys.of(candidate.name())) && !isKnown(candidate.name()))
                loadFound(candidate, sorted.order(), skipped);
    }

    @Override
    public JavaPlugin load(PluginCandidate candidate) throws InvalidPluginException {
        ManagedPlugin plugin = this.factory.create(candidate);
        add(plugin);
        return plugin.plugin();
    }

    @Override
    public boolean isKnown(String name) {
        return this.plugins.containsKey(this.keys.of(name));
    }

    @Override
    public List<PluginCandidate> live() {
        return this.plugins.values().stream().filter(this::isLive).map(ManagedPlugin::candidate).toList();
    }

    @Override
    public void enableAll() {
        enableAt(PluginLoadOrder.STARTUP);
    }

    @Override
    public void enablePostWorld() {
        enableAt(PluginLoadOrder.POSTWORLD);
    }

    @Override
    public void disableAll() {
        List<ManagedPlugin> reversed = new ArrayList<>(this.plugins.values());
        Collections.reverse(reversed);
        for (ManagedPlugin plugin : reversed)
            if (isLive(plugin)) this.transitions.disable(plugin);
    }

    @Override
    public void clear() {
        disableAll();
        this.plugins = new LinkedHashMap<>();
        this.states.clear();
        this.declarations.clear();
    }

    @Override
    public boolean enable(String name) {
        ManagedPlugin plugin = this.plugins.get(this.keys.of(name));
        return plugin != null && this.states.of(plugin) == PluginState.LOADED && enableOne(plugin);
    }

    @Override
    public boolean disable(String name) {
        ManagedPlugin plugin = this.plugins.get(this.keys.of(name));
        if (plugin == null || !isLive(plugin)) return false;
        retireDependentsOf(plugin);
        this.transitions.disable(plugin);
        return true;
    }

    @Override
    public List<JavaPlugin> plugins() {
        return this.plugins.values().stream().filter(this::hasNotFailed).map(ManagedPlugin::plugin).toList();
    }

    @Override
    public Optional<JavaPlugin> plugin(String name) {
        return Optional.ofNullable(this.plugins.get(this.keys.of(name))).filter(this::hasNotFailed)
                .map(ManagedPlugin::plugin);
    }

    private boolean hasNotFailed(ManagedPlugin plugin) {
        return this.states.of(plugin) != PluginState.FAILED;
    }

    private void loadFound(PluginCandidate candidate, List<PluginCandidate> all, Set<String> skipped) {
        try {
            load(candidate);
        } catch (InvalidPluginException | RuntimeException | LinkageError e) {
            this.logger.error("Could not load {}", candidate.name(), e);
            for (String dependent : this.dependents.find(candidate, all, List.of()))
                if (skipped.add(this.keys.of(dependent)))
                    this.logger.error("Could not load {}: it requires {}, which could not be loaded", dependent,
                            candidate.name());
        }
    }

    private void add(ManagedPlugin plugin) {
        Map<String, ManagedPlugin> next = new LinkedHashMap<>(this.plugins);
        next.put(this.keys.of(plugin.candidate().name()), plugin);
        this.plugins = next;
    }

    private void enableAt(PluginLoadOrder order) {
        for (ManagedPlugin plugin : List.copyOf(this.plugins.values()))
            if (this.states.of(plugin) == PluginState.LOADED && loadsAt(plugin, order)) enableOne(plugin);
    }

    private boolean loadsAt(ManagedPlugin plugin, PluginLoadOrder order) {
        return plugin.candidate().descriptor().meta().getLoadOrder() == order;
    }

    private boolean enableOne(ManagedPlugin plugin) {
        if (this.transitions.enable(plugin)) return true;
        retireDependentsOf(plugin);
        this.transitions.fail(plugin);
        return false;
    }

    private void retireDependentsOf(ManagedPlugin plugin) {
        List<ManagedPlugin> reversed = new ArrayList<>(this.plugins.values());
        Collections.reverse(reversed);
        this.retirement.retire(plugin, reversed.stream().filter(this::isLive).toList());
    }

    private boolean isLive(ManagedPlugin plugin) {
        PluginState state = this.states.of(plugin);
        return state == PluginState.ENABLED || state == PluginState.LOADED;
    }
}
