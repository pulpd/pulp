package dev.pulpd.pulp.impl.plugin.lifecycle.call;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

/**
 * Logs "Disabling" and then disables a plugin, which runs {@code onDisable}.
 */
public final class DisableCall implements PluginCall {

    private final Logger logger;

    /**
     * Creates a call.
     *
     * @param logger where the step is logged
     */
    public DisableCall(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void run(JavaPlugin plugin) {
        this.logger.info("Disabling {}", plugin.getPluginMeta().getDisplayName());
        plugin.setEnabled(false);
    }
}
