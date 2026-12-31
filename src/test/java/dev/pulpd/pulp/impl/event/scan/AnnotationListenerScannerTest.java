package dev.pulpd.pulp.impl.event.scan;

import dev.pulpd.pulp.impl.event.fixture.*;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnnotationListenerScannerTest {

    @Mock
    private ListenerMethods methods;

    @Mock
    private HandlerExecutorFactory executors;

    @Mock
    private Logger logger;

    @Mock
    private Plugin plugin;

    @Mock
    private PluginMeta meta;

    @Mock
    private EventExecutor executor;

    private AnnotationListenerScanner scanner;

    @BeforeEach
    void setUp() {
        this.scanner = new AnnotationListenerScanner(this.methods, this.executors, this.logger);
    }

    private void named() {
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Shop v1.0");
    }

    private void offering(Class<?> type, String... names) throws Exception {
        Set<Method> found = new HashSet<>();
        for (Method method : type.getDeclaredMethods())
            if (List.of(names).contains(method.getName())) found.add(method);
        when(this.methods.of(type)).thenReturn(found);
    }

    @Test
    void registersAHandlerWithItsPriorityAndIgnoreCancelled() throws Exception {
        FixtureListener listener = new FixtureListener();
        offering(FixtureListener.class, "onPublic");
        when(this.executors.create(any(), any())).thenReturn(this.executor);

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(listener, this.plugin);

        RegisteredListener registered = found.get(FixtureEvent.class).iterator().next();
        assertSame(listener, registered.getListener());
        assertSame(this.plugin, registered.getPlugin());
        assertEquals(EventPriority.HIGH, registered.getPriority());
        assertTrue(registered.isIgnoringCancelled());
        verify(this.executors).create(FixtureListener.class.getMethod("onPublic", FixtureEvent.class),
                FixtureEvent.class);
    }

    @Test
    void registersAPrivateHandler() throws Exception {
        offering(FixtureListener.class, "onPrivate");
        when(this.executors.create(any(), any())).thenReturn(this.executor);

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(new FixtureListener(), this.plugin);

        assertEquals(Set.of(FixtureChildEvent.class), found.keySet());
    }

    @Test
    void skipsAMethodWithoutTheAnnotation() throws Exception {
        offering(FixtureListener.class, "plain");

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(new FixtureListener(), this.plugin);

        assertTrue(found.isEmpty());
    }

    @Test
    void logsAHandlerWithNoParameter() throws Exception {
        named();
        offering(FixtureListener.class, "noParameter");

        this.scanner.scan(new FixtureListener(), this.plugin);

        verify(this.logger).error("{} attempted to register an invalid EventHandler method signature \"{}\" in {}",
                "Shop v1.0", FixtureListener.class.getMethod("noParameter").toGenericString(),
                FixtureListener.class);
    }

    @Test
    void skipsAHandlerWithNoParameter() throws Exception {
        named();
        offering(FixtureListener.class, "noParameter");

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(new FixtureListener(), this.plugin);

        assertTrue(found.isEmpty());
    }

    @Test
    void skipsAHandlerWhoseParameterIsNotAnEvent() throws Exception {
        named();
        offering(FixtureListener.class, "notAnEvent");

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(new FixtureListener(), this.plugin);

        assertTrue(found.isEmpty());
        verify(this.executors, never()).create(any(), any());
    }

    @Test
    void skipsTheBridgeMethodOfAGenericHandler() throws Exception {
        offering(FixtureGenericListener.class, "handle");
        when(this.executors.create(any(), any())).thenReturn(this.executor);

        Map<Class<? extends Event>, Set<RegisteredListener>> registered =
                this.scanner.scan(new FixtureGenericListener(), this.plugin);

        assertEquals(Set.of(FixtureEvent.class), registered.keySet());
        assertEquals(1, registered.get(FixtureEvent.class).size());
    }

    @Test
    void skipsTheBridgeMethodOfACovariantHandler() throws Exception {
        offering(FixtureCovariantListener.class, "handle");
        when(this.executors.create(any(), any())).thenReturn(this.executor);

        Map<Class<? extends Event>, Set<RegisteredListener>> registered =
                this.scanner.scan(new FixtureCovariantListener(), this.plugin);

        assertEquals(Set.of(FixtureEvent.class), registered.keySet());
        assertEquals(1, registered.get(FixtureEvent.class).size());
    }

    @Test
    void warnsOnceAboutADeprecatedEvent() throws Exception {
        named();
        when(this.meta.getAuthors()).thenReturn(List.of("cool author"));
        offering(FixtureListener.class, "throwing");
        when(this.executors.create(any(), any())).thenReturn(this.executor);

        this.scanner.scan(new FixtureListener(), this.plugin);

        verify(this.logger).warn(anyString(), any(), any(), any(), any());
    }

    @Test
    void logsAHandlerWhoseEventClassIsMissing() {
        named();
        when(this.methods.of(FixtureListener.class)).thenThrow(new NoClassDefFoundError("Gone"));

        this.scanner.scan(new FixtureListener(), this.plugin);

        verify(this.logger).error("{} failed to register events for {} because {} does not exist", "Shop v1.0",
                FixtureListener.class, "Gone");
    }

    @Test
    void registersNothingWhenAHandlerEventClassIsMissing() {
        named();
        when(this.methods.of(FixtureListener.class)).thenThrow(new NoClassDefFoundError("Gone"));

        Map<Class<? extends Event>, Set<RegisteredListener>> found = this.scanner.scan(new FixtureListener(), this.plugin);

        assertTrue(found.isEmpty());
    }
}
