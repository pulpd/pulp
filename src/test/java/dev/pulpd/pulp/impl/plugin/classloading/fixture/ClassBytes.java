package dev.pulpd.pulp.impl.plugin.classloading.fixture;

import java.io.IOException;
import java.io.InputStream;

/**
 * Reads compiled classes for tests.
 */
public final class ClassBytes {

    private ClassBytes() {}

    /**
     * Reads the class file of a class on the test classpath.
     *
     * @param type the class to read
     * @return the class file's bytes
     * @throws IOException if the class file cannot be read
     */
    public static byte[] of(Class<?> type) throws IOException {
        try (InputStream in = type.getClassLoader().getResourceAsStream(entryName(type))) {
            return in.readAllBytes();
        }
    }

    /**
     * Names the entry a class file has inside a jar.
     *
     * @param type the class
     * @return the entry name, such as {@code com/example/Foo.class}
     */
    public static String entryName(Class<?> type) {
        return type.getName().replace('.', '/') + ".class";
    }
}
