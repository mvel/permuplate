package org.mvel.permuplate.example.drools;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteAnnotation;
import org.mvel.permuplate.PermuteDeclr;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteTypeParam;
import org.mvel.permuplate.PermuteVar;

/**
 * Generates no-ctx consumer and predicate functional interfaces: NCtxConsumer1..6
 * and NCtxPredicate1..6. These complement the ctx-first Consumer/Predicate families
 * and allow callers to omit the context parameter when it is not needed.
 *
 * <p>NCtxConsumer${i}&lt;A, B, ...&gt; and NCtxPredicate${i}&lt;A, B, ...&gt; have i type params
 * (one per fact), no DS/context type. JoinBuilder wraps them to ctx-first form internally.
 */
@Permute(varName = "i", from = "1", to = "6", className = "${F}${i}",
         inline = false, keepTemplate = false,
         extraVars = {@PermuteVar(varName = "F", values = {"NCtxConsumer", "NCtxPredicate"})},
         macros = {"method=${F == 'NCtxConsumer' ? 'accept' : 'test'}",
                   "ret=${F == 'NCtxConsumer' ? 'void' : 'boolean'}"})
@PermuteAnnotation("@FunctionalInterface")
public interface FunctionalTemplate2<
        @PermuteTypeParam(varName = "j", from = "1", to = "${i}", name = "${alpha(j)}") A> {

    @PermuteDeclr(type = "${ret}", name = "${method}")
    void accept(@PermuteParam(varName = "j", from = "1", to = "${i}",
                              type = "${alpha(j)}", name = "${lower(j)}") A a);
}
