package dev.pulpd.pulp.impl.plugin.declaration.fixture;

import dev.pulpd.pulp.impl.plugin.declaration.Declaration;
import dev.pulpd.pulp.impl.plugin.declaration.DeclarationSnapshot;

import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Builds declaration snapshots.
 */
public final class Snapshots {

    private Snapshots() {}

    /**
     * Creates a snapshot of declarations.
     *
     * @param declarations the declarations
     * @return the snapshot
     */
    public static DeclarationSnapshot of(Declaration... declarations) {
        return new DeclarationSnapshot(Arrays.stream(declarations)
                .collect(Collectors.toMap(Declaration::key, Function.identity())));
    }
}
