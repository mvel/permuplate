package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteAnnotation;
import org.mvel.permuplate.PermuteCase;
import org.mvel.permuplate.PermuteImport;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteThrows;

/**
 * Demonstrates @PermuteAnnotation, @PermuteThrows, @PermuteCase, and @PermuteImport.
 *
 * Generates AnnotatedCallable3 through AnnotatedCallable5. Each generated class:
 * - has {@code @SuppressWarnings("unchecked")} added via @PermuteAnnotation
 * - has {@code import java.io.IOException} added via @PermuteImport (used by the throws clause)
 * - declares {@code throws IOException} on execute() via @PermuteThrows
 * - has additional switch cases on arity(int) generated via @PermuteCase
 */
@Permute(varName = "i", from = "3", to = "5", className = "AnnotatedCallable${i}")
@PermuteAnnotation("@SuppressWarnings(\"unchecked\")")
@PermuteImport("java.io.IOException")
public class AnnotatedCallable2 {

    @PermuteThrows("java.io.IOException")
    public void execute(
            @PermuteParam(varName = "j", from = "1", to = "${i}", type = "Object", name = "arg${j}") Object arg1) {
    }

    @PermuteCase(varName = "k", from = "2", to = "${i}", index = "${k}", body = "return ${k};")
    public int arity(int index) {
        switch (index) {
            case 1:
                return 1;
            default:
                throw new IllegalArgumentException("No arity at index: " + index);
        }
    }
}
