package io.github.pulpd.pulp.impl.plugin.key.fixture;

import java.util.Locale;

import io.github.pulpd.pulp.impl.plugin.key.NameKey;

import static io.github.pulpd.pulp.fixture.Mocks.lenient;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Builds mocked name keys.
 */
public final class NameKeys {

    private NameKeys() {}

    /**
     * Mocks a {@link NameKey} that lowercases names
     *
     * @return a key function that lowercases names
     */
    public static NameKey lowerCase() {
        NameKey keys = lenient(NameKey.class);
        when(keys.of(anyString())).thenAnswer(call -> call.<String>getArgument(0).toLowerCase(Locale.ROOT));
        return keys;
    }
}
