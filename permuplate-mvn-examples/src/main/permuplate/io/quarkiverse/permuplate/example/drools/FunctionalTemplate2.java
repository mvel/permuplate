package io.quarkiverse.permuplate.example.drools;

import io.quarkiverse.permuplate.Permute;
import io.quarkiverse.permuplate.PermuteAnnotation;
import io.quarkiverse.permuplate.PermuteDeclr;
import io.quarkiverse.permuplate.PermuteParam;
import io.quarkiverse.permuplate.PermuteTypeParam;
import io.quarkiverse.permuplate.PermuteVar;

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
