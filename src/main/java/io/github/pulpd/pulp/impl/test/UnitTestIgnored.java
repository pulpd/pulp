package io.github.pulpd.pulp.impl.test;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a program element as intentionally ignored by unit test coverage.
 *
 * <p>Elements annotated with {@link UnitTestIgnored @UnitTestIgnored} will have
 * {@code @Generated} applied to their bytecode at compile time for unit tests,
 * causing JaCoCo to exclude them from coverage reports.
 *
 * <p><b>Retention:</b> {@link RetentionPolicy#CLASS}. Present in bytecode
 * but not available at runtime via reflection.
 *
 * <p><b>Usage:</b>
 * <pre>{@code
 * @UnitTestIgnored(reason = "Constructor is only used for DI.")
 * public MyService(RealDependencyA a, RealDependencyB b) {
 *     this.a = a;
 *     this.b = b;
 * }
 * }</pre>
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface UnitTestIgnored {

    /**
     * Provides an explanation for why the annotated element is excluded
     * from unit test coverage reports.
     *
     * @return the reason for excluding the annotated element from coverage
     */
    String reason();

    // todo(fut): reason category enum?
}
