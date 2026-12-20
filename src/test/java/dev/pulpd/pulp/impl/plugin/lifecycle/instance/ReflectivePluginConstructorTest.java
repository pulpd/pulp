package dev.pulpd.pulp.impl.plugin.lifecycle.instance;

import dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture.AbstractConstructible;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture.NoDefaultConstructible;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture.PlainConstructible;
import dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture.ThrowingConstructible;
import org.bukkit.plugin.InvalidPluginException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReflectivePluginConstructorTest {

    private final ReflectivePluginConstructor constructor = new ReflectivePluginConstructor();

    @Test
    void constructsAClassThroughItsNoArgumentConstructor() throws Exception {
        assertInstanceOf(PlainConstructible.class, this.constructor.construct(PlainConstructible.class));
    }

    @Test
    void reportsTheExceptionAConstructorThrows() {
        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.constructor.construct(ThrowingConstructible.class));

        assertInstanceOf(IllegalStateException.class, thrown.getCause());
    }

    @Test
    void reportsAClassWithoutANoArgumentConstructor() {
        InvalidPluginException thrown = assertThrows(InvalidPluginException.class,
                () -> this.constructor.construct(NoDefaultConstructible.class));

        assertInstanceOf(NoSuchMethodException.class, thrown.getCause());
    }

    @Test
    void reportsAClassThatCannotBeInstantiated() {
        assertThrows(InvalidPluginException.class, () -> this.constructor.construct(AbstractConstructible.class));
    }
}
