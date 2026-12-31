package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.List;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JoinedClassLookupTest {

    @Mock
    private LoaderRegistry registry;

    @Mock
    private FinderSearcher searcher;

    @Mock
    private OwnClassFinder first;

    @Mock
    private OwnClassFinder second;

    @Test
    void asksTheJoinedPluginsInOrder() {
        when(this.registry.get("a")).thenReturn(this.first);
        when(this.registry.get("b")).thenReturn(this.second);
        when(this.searcher.search(List.of(this.first, this.second), "X")).then(_ -> String.class);
        JoinedClassLookup lookup = new JoinedClassLookup(this.registry, List.of("a", "b"), this.searcher);

        Class<?> found = lookup.find("X");

        assertSame(String.class, found);
    }

    @Test
    void skipsAJoinedPluginThatIsNotLoaded() {
        when(this.registry.get("missing")).thenReturn(null);
        when(this.registry.get("a")).thenReturn(this.first);
        when(this.searcher.search(List.of(this.first), "X")).thenReturn(null);
        JoinedClassLookup lookup = new JoinedClassLookup(this.registry, List.of("missing", "a"), this.searcher);

        Class<?> found = lookup.find("X");

        assertNull(found);
    }

    @Test
    void asksNoOneWhenNothingWasJoined() {
        when(this.searcher.search(List.of(), "X")).thenReturn(null);
        JoinedClassLookup lookup = new JoinedClassLookup(this.registry, List.of(), this.searcher);

        Class<?> found = lookup.find("X");

        assertNull(found);
    }
}
