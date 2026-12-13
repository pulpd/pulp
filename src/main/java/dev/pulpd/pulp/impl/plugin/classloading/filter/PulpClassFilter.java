package dev.pulpd.pulp.impl.plugin.classloading.filter;

/**
 * Hides Pulp's own classes from plugins except for the public plugin API.
 *
 * @apiNote The rules apply to the parent class loader only, so a plugin that ships its
 *          own classes under {@code dev.pulpd.} (even if bad practice) still loads them
 *          from its jar.
 */
public final class PulpClassFilter implements ParentClassFilter {

    private static final String PLUGIN_API = "dev.pulpd.pulp.api.";
    private static final String PULPD = "dev.pulpd.";

    /**
     * Creates the filter.
     */
    public PulpClassFilter() {}

    /**
     * Checks a class against the rules. First match wins:
     * <ul>
     *     <li><b>Allow:</b> {@code dev.pulpd.pulp.api.*}</li>
     *     <li><b>Deny:</b> {@code dev.pulpd.*}</li>
     *     <li><b>Allow:</b> everything else</li>
     * </ul>
     * @param className the binary name of the class
     * @return {@code true} if a plugin may see the class through its parent
     */
    @Override
    public boolean allows(String className) {
        if (className.startsWith(PLUGIN_API)) return true;
        return !className.startsWith(PULPD);
    }
}
