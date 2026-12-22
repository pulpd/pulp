package dev.pulpd.pulp.impl.event.register;

import dev.pulpd.pulp.impl.event.scan.ListenerScanner;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

import java.util.Map;
import java.util.Set;

/**
 * Registers listeners in the {@code HandlerList} of each event class.
 */
public final class HandlerListEventRegistrar implements EventRegistrar {

    private final ListenerScanner scanner;
    private final HandlerListFinder finder;

    /**
     * Creates a registrar.
     *
     * @param scanner finds the handler methods of a listener
     * @param finder finds the handler list of an event class
     */
    public HandlerListEventRegistrar(ListenerScanner scanner, HandlerListFinder finder) {
        this.scanner = scanner;
        this.finder = finder;
    }

    @Override
    public void registerEvents(Listener listener, Plugin plugin) throws IllegalPluginAccessException {
        requireEnabled(plugin, listener.toString());
        for (Map.Entry<Class<? extends Event>, Set<RegisteredListener>> entry : this.scanner.scan(listener, plugin).entrySet())
            this.finder.find(entry.getKey()).registerAll(entry.getValue());
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin) throws IllegalPluginAccessException {
        registerEvent(event, listener, priority, executor, plugin, false);
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin, boolean ignoreCancelled) throws IllegalPluginAccessException {
        requireEnabled(plugin, listener.toString());
        this.finder.find(event).register(new RegisteredListener(listener, executor, priority, plugin, ignoreCancelled));
    }

    private void requireEnabled(Plugin plugin, String what) {
        if (!plugin.isEnabled())
            throw new IllegalPluginAccessException("Plugin attempted to register " + what + " while not enabled");
    }
}
