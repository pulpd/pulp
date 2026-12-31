package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import dev.pulpd.pulp.impl.plugin.classloading.PluginClassLoader;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture.FixturePlugin;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassLoaderPluginInstantiatorTest {

    private static final String MAIN = "com.shop.Main";

    @Mock
    private PluginConstructor constructor;

    @Mock
    private PluginClassLoader loader;

    @Mock
    private PluginMeta meta;

    @Mock
    private JavaPlugin plugin;

    private ClassLoaderPluginInstantiator instantiator;

    @BeforeEach
    void setUp() {
        this.instantiator = new ClassLoaderPluginInstantiator(this.constructor);
        when(this.loader.getConfiguration()).thenReturn(this.meta);
    }

    @Test
    void constructsTheMainClassTheLoaderFinds() throws Exception {
        when(this.meta.getMainClass()).thenReturn(MAIN);
        when(this.loader.loadClass(MAIN)).then(_ -> FixturePlugin.class);
        when(this.constructor.construct(FixturePlugin.class)).then(_ -> this.plugin);

        JavaPlugin created = this.instantiator.instantiate(this.loader);

        assertSame(this.plugin, created);
    }

    @Test
    void refusesAMainClassInTheBukkitPackage() {
        when(this.meta.getMainClass()).thenReturn("org.bukkit.Main");

        assertThrows(InvalidPluginException.class, () -> this.instantiator.instantiate(this.loader));

        verifyNoInteractions(this.constructor);
    }

    @Test
    void reportsAMainClassTheLoaderCannotFind() throws Exception {
        ClassNotFoundException misisng = new ClassNotFoundException(MAIN);
        when(this.meta.getMainClass()).thenReturn(MAIN);
        when(this.loader.loadClass(MAIN)).thenThrow(misisng);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.instantiator.instantiate(this.loader));

        assertSame(misisng, thrown.getCause());
    }

    @Test
    void reportsAMainClassWhoseDependenciesAreMissing() throws Exception {
        NoClassDefFoundError missing = new NoClassDefFoundError("com/other/Api");
        when(this.meta.getMainClass()).thenReturn(MAIN);
        when(this.loader.loadClass(MAIN)).thenThrow(missing);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.instantiator.instantiate(this.loader));

        assertSame(missing, thrown.getCause());
    }

    @Test
    void reportsAMainClassThatIsNotAPlugin() throws Exception {
        when(this.meta.getMainClass()).thenReturn(MAIN);
        when(this.loader.loadClass(MAIN)).then(_ -> String.class);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.instantiator.instantiate(this.loader));

        assertInstanceOf(ClassCastException.class, thrown.getCause());
    }

    @Test
    void passesOnTheFailureOfTheConstructor() throws Exception {
        InvalidPluginException failure = new InvalidPluginException("no constructor");
        when(this.meta.getMainClass()).thenReturn(MAIN);
        when(this.loader.loadClass(MAIN)).then(_ -> FixturePlugin.class);
        when(this.constructor.construct(FixturePlugin.class)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.instantiator.instantiate(this.loader));

        assertSame(failure, thrown);
    }
}
