package dev.pulpd.pulp.impl.plugin.key.fixture;

import java.util.Locale;

import dev.pulpd.pulp.impl.plugin.key.NameKey;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Builds mocked name keys.
 */
public final class NameKeys {

    private NameKeys() {}

    /**
     * Mocks a {@link NameKey} that lowercases names.
     *
     * @return a key function that lowercases names
     */
    public static NameKey lowerCase() {
        NameKey keys = mock(NameKey.class);
        lowerCase(keys);
        return keys;
    }

    /**
     * Stubs a mocked {@link NameKey} to lowercase names.
     *
     * @param keys the mock to stub
     */
    public static void lowerCase(NameKey keys) {
        when(keys.of(anyString())).thenAnswer(call -> call.<String>getArgument(0).toLowerCase(Locale.ROOT));
    }
}
