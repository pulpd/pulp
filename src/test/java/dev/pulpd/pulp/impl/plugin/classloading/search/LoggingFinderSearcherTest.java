package dev.pulpd.pulp.impl.plugin.classloading.search;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import dev.pulpd.pulp.impl.plugin.classloading.visibility.OwnClassFinder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoggingFinderSearcherTest {

    @Mock
    private Logger logger;

    @Mock
    private OwnClassFinder first;

    @Mock
    private OwnClassFinder second;

    private LoggingFinderSearcher searcher;

    @BeforeEach
    void setUp() {
        this.searcher = new LoggingFinderSearcher(this.logger);
    }

    @Test
    void returnsTheFirstClassFound() {
        when(this.first.findOwn("X")).thenReturn(null);
        when(this.second.findOwn("X")).then(_ -> String.class);

        Class<?> found = this.searcher.search(List.of(this.first, this.second), "X");

        assertSame(String.class, found);
    }

    @Test
    void stopsAskingOnceAClassIsFound() {
        when(this.first.findOwn("X")).then(_ -> String.class);

        this.searcher.search(List.of(this.first, this.second), "X");

        verify(this.second, never()).findOwn("X");
    }

    @Test
    void findsNothingWithoutPlugins() {
        Class<?> found = this.searcher.search(List.of(), "X");

        assertNull(found);
    }

    @Test
    void logsAPluginWhoseJarCannotBeRead() {
        UncheckedIOException failure = new UncheckedIOException(new IOException("closed"));
        when(this.first.findOwn("X")).thenThrow(failure);
        when(this.second.findOwn("X")).then(_ -> String.class);

        this.searcher.search(List.of(this.first, this.second), "X");

        verify(this.logger).warn(anyString(), eq("X"), eq(this.first), eq(failure));
    }

    @Test
    void asksTheNextPluginWhenAJarCannotBeRead() {
        UncheckedIOException failure = new UncheckedIOException(new IOException("closed"));
        when(this.first.findOwn("X")).thenThrow(failure);
        when(this.second.findOwn("X")).then(_ -> String.class);

        Class<?> found = this.searcher.search(List.of(this.first, this.second), "X");

        assertSame(String.class, found);
    }

    @Test
    void doesNotHideOtherErrors() {
        when(this.first.findOwn("X")).thenThrow(new ClassFormatError("bad"));

        assertThrows(ClassFormatError.class, () -> this.searcher.search(List.of(this.first), "X"));
    }
}
