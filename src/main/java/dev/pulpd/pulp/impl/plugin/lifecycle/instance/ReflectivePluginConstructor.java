package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import org.bukkit.plugin.InvalidPluginException;

import java.lang.reflect.InvocationTargetException;

/**
 * Constructs a plugin by reflection. This is the only place in the lifecycle that relies on
 * reflection.
 */
public final class ReflectivePluginConstructor implements PluginConstructor {

    /**
     * Creates a constructor.
     */
    public ReflectivePluginConstructor() {}

    @Override
    public <T> T construct(Class<T> type) throws InvalidPluginException {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException e) {
            throw new InvalidPluginException("Cannot construct " + type.getName(), e.getCause());
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new InvalidPluginException("Cannot construct " + type.getName(), e);
        }
    }
}
