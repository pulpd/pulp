package dev.pulpd.pulp.impl.event.scan;

import dev.pulpd.pulp.impl.event.fixture.FixtureListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReflectiveListenerMethodsTest {

    private ReflectiveListenerMethods methods;

    @BeforeEach
    void setUp() {
        this.methods = new ReflectiveListenerMethods();
    }

    @Test
    void listsPublicAndPrivateHandlers() {
        Set<String> names = this.methods.of(FixtureListener.class).stream()
                .map(Method::getName).collect(Collectors.toSet());

        assertTrue(names.containsAll(Set.of("onPublic", "onPrivate", "plain")));
    }

    @Test
    void listsInheritedPublicMethods() {
        Set<String> names = this.methods.of(FixtureListener.class).stream()
                .map(Method::getName).collect(Collectors.toSet());

        assertTrue(names.contains("hashCode"));
    }
}
