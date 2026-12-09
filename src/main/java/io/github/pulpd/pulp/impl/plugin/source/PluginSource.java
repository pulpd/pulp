package io.github.pulpd.pulp.impl.plugin.source;

import java.io.IOException;
import java.util.List;

/**
 * Supplies the plugin archives the game should consider loading.
 */
@FunctionalInterface
public interface PluginSource {

    /**
     * Opens every archive this source holds. The caller owns the archives and must close them.
     *
     * @return the open archives, in a stable order
     * @throws IOException if the source itself cannot be read
     */
    List<PluginArchive> open() throws IOException;
}
