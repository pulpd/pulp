package dev.pulpd.pulp.impl.event.scan;

import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Calls an event handler method by reflection, ignoring any return value.
 */
public final class MethodEventExecutor implements EventExecutor {

    private final Method method;
    private final Class<? extends Event> clazz;

    /**
     * Creates an executor.
     *
     * @param method the handler method, already made accessible
     * @param clazz the event class the method takes
     */
    public MethodEventExecutor(Method method, Class<? extends Event> clazz) {
        this.method = method;
        this.clazz = clazz;
    }

    @Override
    public void execute(@NotNull Listener listener, @NotNull Event event) throws EventException {
        if (!this.clazz.isAssignableFrom(event.getClass())) return;
        try {
            this.method.invoke(listener, event);
        } catch (InvocationTargetException e) {
            throw new EventException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new EventException(e);
        }
    }
}
