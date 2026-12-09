package io.github.pulpd.pulp.impl.plugin.dependency;

/**
 * Records that a plugin cannot load and why.
 *
 * @param plugin the plugin's name
 * @param reason a sentence fragment for the log
 */
public record LoadFailure(String plugin, String reason) {
}
