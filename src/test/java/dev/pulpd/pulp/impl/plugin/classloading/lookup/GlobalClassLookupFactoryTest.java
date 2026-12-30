package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import dev.pulpd.pulp.impl.plugin.key.fixture.NameKeys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalClassLookupFactoryTest {

    @Mock
    private NameKey keys;

    @Mock
    private LoaderRegistry registry;

    @Mock
    private FinderSearcher searcher;

    @Mock
    private GlobalClassLookupConstructor constructor;

    @Mock
    private ClassLookup lookup;

    private GlobalClassLookupFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new GlobalClassLookupFactory(this.registry, this.keys, this.searcher, this.constructor);
    }

    @Test
    void createsALookupKeyedByTheLowerCasedPluginName() {
        when(this.keys.of("Shop")).thenReturn("shop");
        when(this.constructor.create(this.registry, "shop", this.searcher)).thenReturn(this.lookup);
        Descriptor descriptor = Descriptors.descriptor("Shop");

        ClassLookup created = this.factory.create(descriptor);

        assertSame(this.lookup, created);
    }
}
