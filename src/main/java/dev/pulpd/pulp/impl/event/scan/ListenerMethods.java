package dev.pulpd.pulp.impl.event.scan;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * Lists the methods of a listener class that might handle events.
 */
@FunctionalInterface
public interface ListenerMethods {

    /**
     * Lists the public and the declared methods of a class.
     *
     * @param type the listener's class
     * @return every public method, including inherited ones, and every method the class declares
     * @throws NoClassDefFoundError if a class the listener refers to is missing
     */
    Set<Method> of(Class<?> type);
}
