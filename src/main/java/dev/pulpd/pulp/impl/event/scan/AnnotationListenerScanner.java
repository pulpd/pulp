package dev.pulpd.pulp.impl.event.scan;

import org.bukkit.Warning;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Finds the methods of a listener that carry {@link EventHandler}.
 *
 * <p>Bridge and synthetic methods are skipped so an event is not handled twice and methods with
 * bad signatures are logged and skipped.
 */
public final class AnnotationListenerScanner implements ListenerScanner {

    private final ListenerMethods methods;
    private final HandlerExecutorFactory executors;
    private final Logger logger;

    /**
     * Creates a scanner.
     *
     * @param methods lists the methods of a listener class
     * @param executors makes the executor of each handler
     * @param logger where problems with a listener are logged
     */
    public AnnotationListenerScanner(ListenerMethods methods, HandlerExecutorFactory executors, Logger logger) {
        this.methods = methods;
        this.executors = executors;
        this.logger = logger;
    }

    @Override
    public Map<Class<? extends Event>, Set<RegisteredListener>> scan(Listener listener, Plugin plugin) {
        Map<Class<? extends Event>, Set<RegisteredListener>> found = new HashMap<>();
        Set<Method> candidates;
        try {
            candidates = this.methods.of(listener.getClass());
        } catch (NoClassDefFoundError e) {
            this.logger.error("{} failed to register events for {} because {} does not exist",
                    plugin.getPluginMeta().getDisplayName(), listener.getClass(), e.getMessage());
            return found;
        }
        for (Method method : candidates) {
            EventHandler handler = method.getAnnotation(EventHandler.class);
            if (handler == null || method.isBridge() || method.isSynthetic()) continue;
            Class<? extends Event> eventClass = eventClassOf(method, listener, plugin);
            if (eventClass == null) continue;
            method.setAccessible(true);
            warnIfDeprecated(eventClass, method, plugin);
            found.computeIfAbsent(eventClass, key -> new HashSet<>()).add(new RegisteredListener(
                    listener, this.executors.create(method, eventClass), handler.priority(), plugin,
                    handler.ignoreCancelled()));
        }
        return found;
    }

    private Class<? extends Event> eventClassOf(Method method, Listener listener, Plugin plugin) {
        Class<?>[] params = method.getParameterTypes();
        if (params.length == 1 && Event.class.isAssignableFrom(params[0]))
            return params[0].asSubclass(Event.class);
        this.logger.error("{} attempted to register an invalid EventHandler method signature \"{}\" in {}",
                plugin.getPluginMeta().getDisplayName(), method.toGenericString(), listener.getClass());
        return null;
    }

    private void warnIfDeprecated(Class<? extends Event> clazz, Method method, Plugin plugin) {
        for (Class<?> type = clazz; Event.class.isAssignableFrom(type); type = type.getSuperclass()) {
            if (type.getAnnotation(Deprecated.class) == null) continue;
            Warning warning = type.getAnnotation(Warning.class);
            if (Warning.WarningState.DEFAULT.printFor(warning))
                this.logger.warn("\"{}\" has registered a listener for {} on method \"{}\", but the event is deprecated; please notify the authors {}",
                        plugin.getPluginMeta().getDisplayName(), type.getName(), method.toGenericString(),
                        plugin.getPluginMeta().getAuthors());
            return;
        }
    }
}
