package dev.pulpd.pulp.impl.event.scan;

import org.bukkit.event.Event;
import org.bukkit.plugin.EventExecutor;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/**
 * Creates the executors that call event handler methods, and warns about handlers that return a
 * value.
 *
 * @implNote {@code EventExecutor.create} needs a server to be set when the handler returns a value
 *           so those handlers don't go through it and instead use {@link MethodEventExecutor},
 *           logging a similar warning.
 */
public final class ApiHandlerExecutorFactory implements HandlerExecutorFactory {

    private final Logger logger;

    /**
     * Creates a factory.
     *
     * @param logger where the warning about a handler that returns a value is logged
     */
    public ApiHandlerExecutorFactory(Logger logger) {
        this.logger = logger;
    }

    @Override
    public EventExecutor create(Method method, Class<? extends Event> clazz) {
        if (method.getReturnType() == void.class) return EventExecutor.create(method, clazz);
        this.logger.warn("{}.{} returns {} but is an event handler, so the value is ignored",
                method.getDeclaringClass().getName(), method.getName(), method.getReturnType().getName());
        return new MethodEventExecutor(method, clazz);
    }
}
