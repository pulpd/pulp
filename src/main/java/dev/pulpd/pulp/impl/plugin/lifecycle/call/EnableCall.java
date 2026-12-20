package dev.pulpd.pulp.impl.plugin.lifecycle.call;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

/**
 * Logs "Enabling" and then enables a plugin, which runs {@code onEnable}.
 */
public final class EnableCall implements PluginCall {

    private final Logger logger;

    /**
     * Creates a call.
     *
     * @param logger where the step is logged
     */
    public EnableCall(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void run(JavaPlugin plugin) {
        this.logger.info("Enabling {}", plugin.getPluginMeta().getDisplayName());
        plugin.setEnabled(true);
    }
}
