package dev.pulpd.pulp.impl.plugin.lifecycle.call;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

/**
 * Logs "Loading" and then runs {@code onLoad}.
 */
public final class LoadCall implements PluginCall {

    private final Logger logger;

    /**
     * Creates a call.
     *
     * @param logger where the step is logged
     */
    public LoadCall(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void run(JavaPlugin plugin) {
        this.logger.info("Loading {}", plugin.getPluginMeta().getDisplayName());
        plugin.onLoad();
    }
}
