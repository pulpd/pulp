package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.Map;

import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.descriptor.fixture.Descriptors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KindClassLookupFactoryTest {

    @Mock
    private ClassLookupFactory legacy;

    @Mock
    private ClassLookupFactory paper;

    @Mock
    private ClassLookup lookup;

    private Descriptor descriptor;

    @BeforeEach
    void setUp() {
        this.descriptor = Descriptors.descriptor();
    }

    @Test
    void delegatesToTheFactoryForTheDescriptorKind() {
        when(this.legacy.create(this.descriptor)).thenReturn(this.lookup);
        KindClassLookupFactory factory = new KindClassLookupFactory(
                Map.of(DescriptorKind.LEGACY, this.legacy, DescriptorKind.PAPER, this.paper));

        ClassLookup created = factory.create(this.descriptor);

        assertSame(this.lookup, created);
    }

    @Test
    void failsForAKindWithoutAFactory() {
        KindClassLookupFactory factory = new KindClassLookupFactory(Map.of(DescriptorKind.PAPER, this.paper));

        assertThrows(IllegalStateException.class, () -> factory.create(this.descriptor));
    }
}
