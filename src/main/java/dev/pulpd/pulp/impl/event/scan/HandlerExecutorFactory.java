package dev.pulpd.pulp.impl.event.scan;

import org.bukkit.event.Event;
import org.bukkit.plugin.EventExecutor;

import java.lang.reflect.Method;

/**
 * Makes the executor that calls one handler method.
 */
@FunctionalInterface
public interface HandlerExecutorFactory {

    /**
     * Creates an executor for a handler method.
     *
     * @param method the handler method
     * @param clazz the event class the method takes
     * @return the executor that calls the method
     */
    EventExecutor create(Method method, Class<? extends Event> clazz);
}
