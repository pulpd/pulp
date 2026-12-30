package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import dev.pulpd.pulp.impl.plugin.key.NameKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JoinedClassLookupFactoryTest {

    @Mock
    private NameKey keys;

    @Mock
    private LoaderRegistry registry;

    @Mock
    private FinderSearcher searcher;

    @Mock
    private JoinedClassLookupConstructor constructor;

    @Mock
    private ClassLookup lookup;

    private JoinedClassLookupFactory factory;

    @BeforeEach
    void setUp() {
        this.factory = new JoinedClassLookupFactory(this.registry, this.keys, this.searcher, this.constructor);
    }

    @Test
    void createsALookupOverTheKeysOfTheDependenciesThatJoinTheClasspath() {
        Dependency joined = new Dependency("Vault", true, DependencyPosition.BEFORE, true);
        Dependency apart = new Dependency("Other", true, DependencyPosition.BEFORE, false);
        when(this.keys.of("Vault")).thenReturn("vault");
        when(this.constructor.create(this.registry, List.of("vault"), this.searcher)).thenReturn(this.lookup);
        Descriptor descriptor = Descriptors.descriptor(joined, apart);

        ClassLookup created = this.factory.create(descriptor);

        assertSame(this.lookup, created);
    }
}
