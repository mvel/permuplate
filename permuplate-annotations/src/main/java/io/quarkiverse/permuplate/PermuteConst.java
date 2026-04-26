package io.quarkiverse.permuplate;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Replaces a field's initializer value with the result of a JEXL expression.
 *
 * <p>
 * Applied to a field in a template class, the expression is evaluated with
 * the current permutation variables in scope and the result replaces the
 * initializer value in each generated class.
 *
 * <pre>{@code
 * @PermuteConst("${i}")
 * int ARITY = 2; // becomes 3 in Consumer3, 4 in Consumer4, etc.
 * }</pre>
 *
 * <p>
 * Supports integer results (written as an integer literal) and string results
 * (written as a string literal). The annotation is stripped from generated output.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.SOURCE)
public @interface PermuteConst {
    String value();
}
