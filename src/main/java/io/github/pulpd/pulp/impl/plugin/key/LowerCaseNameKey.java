package io.github.pulpd.pulp.impl.plugin.key;

import java.util.Locale;

/**
 * Keys plugin names by their lowercase form, so names compare ignoring case.
 */
public final class LowerCaseNameKey implements NameKey {

    /**
     * Creates the key function.
     */
    public LowerCaseNameKey() {}

    @Override
    public String of(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
