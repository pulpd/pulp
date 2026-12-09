package io.github.pulpd.pulp.impl.plugin.key;

/**
 * Turns a plugin name into the key used to compare plugin names.
 */
@FunctionalInterface
public interface NameKey {

    /**
     * Turns one plugin name into its key.
     *
     * @param name the plugin's name
     * @return the key, equal for names that only differ by case
     */
    String of(String name);
}
