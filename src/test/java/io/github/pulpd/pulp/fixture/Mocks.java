package io.github.pulpd.pulp.fixture;

import org.mockito.quality.Strictness;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

/**
 * Helpers for mocking.
 */
public final class Mocks {

    private Mocks() {}

    /**
     * Creates a lenient mock.
     *
     * @param type the type to mock
     * @return the lenient mock
     * @param <T> the mocked type
     */
    public static <T> T lenient(Class<T> type) {
        return mock(type, withSettings().strictness(Strictness.LENIENT));
    }
}
