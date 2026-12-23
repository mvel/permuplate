package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteBody;
import org.mvel.permuplate.PermuteMethod;

/**
 * Demonstrates {@code @PermuteMethod(values={"sync","async"})} — string-set method overloads.
 *
 * <p>
 * Template {@code MultiProtocol2} generates {@code MultiProtocol3..4}.
 * Each generated class has {@code syncExecute()} and {@code asyncExecute()} overloads
 * produced by the string-set {@code @PermuteMethod}.
 */
@Permute(varName = "i", from = "3", to = "4", className = "MultiProtocol${i}")
public class MultiProtocol2 {

    @PermuteMethod(varName = "T", values = { "sync", "async" }, name = "${T}Execute")
    @PermuteBody(body = "{ return \"${T}-${i}\"; }")
    public String executeTemplate() {
        return "";
    }
}
