package dev.pulpd.pulp.impl.event.register;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.IllegalPluginAccessException;

import java.lang.reflect.Method;

/**
 * Calls an event class's static {@code getHandlerList} method by reflection, looking in its
 * superclasses when the class does not declare it.
 */
public final class StaticHandlerListFinder implements HandlerListFinder {

    private static final String METHOD = "getHandlerList";

    /**
     * Creates the finder.
     */
    public StaticHandlerListFinder() {}

    @Override
    public HandlerList find(Class<? extends Event> clazz) throws IllegalPluginAccessException {
        Class<? extends Event> owner = ownerOf(clazz);
        try {
            Method method = owner.getDeclaredMethod(METHOD);
            method.setAccessible(true);
            return (HandlerList) method.invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalPluginAccessException(e.toString());
        }
    }

    /**
     * Finds the event class, the given one or a parent, that declares the static handler list.
     *
     * @param clazz the event class to start from
     * @return the class that declares {@code getHandlerList}
     * @throws IllegalPluginAccessException if no class up to Event declares a handler list
     */
    private Class<? extends Event> ownerOf(Class<? extends Event> clazz) {
        Class<? extends Event> type = clazz;
        while (!declares(type)) {
            Class<?> parent = type.getSuperclass();
            if (parent == null || parent.equals(Event.class) || !Event.class.isAssignableFrom(parent))
                throw new IllegalPluginAccessException("Unable to find handler list for event " + clazz.getName()
                        + ". Static getHandlerList method required!");
            type = parent.asSubclass(Event.class);
        }
        return type;
    }

    private boolean declares(Class<?> type) {
        try {
            type.getDeclaredMethod(METHOD);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
