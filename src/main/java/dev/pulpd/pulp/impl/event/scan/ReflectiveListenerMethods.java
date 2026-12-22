package dev.pulpd.pulp.impl.event.scan;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Lists a class's methods by reflection, including inherited and declared ones, which includes
 * private ones.
 */
public final class ReflectiveListenerMethods implements ListenerMethods {

    /**
     * Creates the lister.
     */
    public ReflectiveListenerMethods() {}

    @Override
    public Set<Method> of(Class<?> type) {
        Set<Method> methods = new HashSet<>();
        methods.addAll(Set.of(type.getMethods()));
        methods.addAll(Set.of(type.getDeclaredMethods()));
        return methods;
    }
}
