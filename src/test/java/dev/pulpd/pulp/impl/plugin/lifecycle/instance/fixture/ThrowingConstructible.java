package dev.pulpd.pulp.impl.plugin.lifecycle.instance.fixture;

/**
 * A class for constructor tests.
 */
public class ThrowingConstructible {

    /**
     * Creates the fixture.
     */
    public ThrowingConstructible() {
        throw new IllegalStateException("boom!");
    }
}
