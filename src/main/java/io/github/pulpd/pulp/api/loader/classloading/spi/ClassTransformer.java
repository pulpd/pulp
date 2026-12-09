package io.github.pulpd.pulp.api.loader.classloading.spi;

/**
 * Rewrites a plugin class's bytecode before it is defined.
 */
@FunctionalInterface
public interface ClassTransformer {

    /**
     * A transformer that returns every class unchanged.
     */
    ClassTransformer NONE = (name, bytes) -> bytes;

    /**
     * Transforms one class read from a plugin jar.
     *
     * @param className the binary name, e.g. {@code com.example.MyPlugin}
     * @param bytes the class file as read from the plugin jar
     * @return the class file to define; {@code bytes} itself if nothing changed
     */
    byte[] transform(String className, byte[] bytes);
}
