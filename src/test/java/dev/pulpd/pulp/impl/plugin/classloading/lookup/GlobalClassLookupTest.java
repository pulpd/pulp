package dev.pulpd.pulp.impl.plugin.classloading.lookup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.pulpd.pulp.impl.plugin.classloading.search.FinderSearcher;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.LoaderRegistry;
import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalClassLookupTest {

    @Mock
    private LoaderRegistry registry;

    @Mock
    private FinderSearcher searcher;

    @Mock
    private OwnClassFinder self;

    @Mock
    private OwnClassFinder first;

    @Mock
    private OwnClassFinder second;

    private Map<String, OwnClassFinder> open() {
        Map<String, OwnClassFinder> open = new LinkedHashMap<>();
        open.put("first", this.first);
        open.put("self", this.self);
        open.put("second", this.second);
        return open;
    }

    @Test
    void asksEveryOpenPluginExceptTheAskingOne() {
        when(this.registry.open()).thenReturn(open());
        when(this.searcher.search(List.of(this.first, this.second), "com.example.Api"))
                .thenAnswer(_ -> String.class);

        assertSame(String.class, new GlobalClassLookup(this.registry, "self", this.searcher).find("com.example.Api"));
    }

    @Test
    void findsNothingWhenNoOtherPluginHasTheClass() {
        when(this.registry.open()).thenReturn(Map.of("self", this.self));
        when(this.searcher.search(List.of(), "com.example.Api")).thenReturn(null);

        assertNull(new GlobalClassLookup(this.registry, "self", this.searcher).find("com.example.Api"));
    }
}
