package org.mvel.permuplate;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Conditionally suppresses a method or constructor from a generated class.
 *
 * <p>
 * When the {@code when} condition evaluates to {@code true}, the annotated method
 * or constructor is removed entirely from the generated class — the compiler catches
 * any attempt to call it. This is the compile-time alternative to throwing at runtime.
 *
 * <p>
 * Example — suppress {@code path()} on the terminal arity class:
 *
 * <pre>{@code
 * @Permute(varName = "i", from = "1", to = "8", className = "PathBuilder${i}")
 * public class PathBuilder1<A> {
 *     @PermuteOmit(when = "i == 8")
 *     public <Z> PathBuilder2<A, Z> path(Function<A, Iterable<Z>> fn) { ... }
 * }
 * // PathBuilder8 has no path() method — compile error if called
 * }</pre>
 *
 * <p>
 * Runs first in the method-level transform pipeline — before {@code @PermuteMethod},
 * {@code @PermuteDeclr}, {@code @PermuteParam}, {@code @PermuteReturn}, and
 * {@code @PermuteBody}. Methods removed by {@code @PermuteOmit} never reach
 * downstream transforms.
 */
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.SOURCE)
public @interface PermuteOmit {
    /**
     * JEXL boolean expression (without surrounding {@code ${...}}).
     * When this evaluates to {@code true}, the method or constructor is omitted
     * from the generated class.
     */
    String when();
}
