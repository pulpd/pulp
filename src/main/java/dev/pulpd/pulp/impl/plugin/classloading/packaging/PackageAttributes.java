package dev.pulpd.pulp.impl.plugin.classloading.packaging;

import org.jspecify.annotations.Nullable;

/**
 * Holds the specification and implementation details a jar manifest gives its package.
 *
 * @param specificationTitle the {@code Specification-Title}, or {@code null} if the manifest has none
 * @param specificationVersion the {@code Specification-Version}, or {@code null} if the manifest has none
 * @param specificationVendor the {@code Specification-Vendor}, or {@code null} if the manifest has none
 * @param implementationTitle the {@code Implementation-Title}, or {@code null} if the manifest has none
 * @param implementationVersion the {@code Implementation-Version}, or {@code null} if the manifest has none
 * @param implementationVendor the {@code Implementation-Vendor}, or {@code null} if the manifest has none
 */
public record PackageAttributes(@Nullable String specificationTitle, @Nullable String specificationVersion,
                                @Nullable String specificationVendor, @Nullable String implementationTitle,
                                @Nullable String implementationVersion, @Nullable String implementationVendor) {
}
