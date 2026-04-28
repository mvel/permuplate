package io.quarkiverse.permuplate.example.drools;

import io.quarkiverse.permuplate.Permute;
import io.quarkiverse.permuplate.PermuteAnnotation;
import io.quarkiverse.permuplate.PermuteDeclr;
import io.quarkiverse.permuplate.PermuteParam;
import io.quarkiverse.permuplate.PermuteTypeParam;
import io.quarkiverse.permuplate.PermuteVar;

/**
 * Generates ctx-at-end consumer and predicate functional interfaces:
 * CtxLastConsumer1..6 and CtxLastPredicate1..6.
 *
 * <p>Each interface takes N fact type params followed by DS (the context) as
 * the final type param. The single abstract method places ctx last:
 * {@code accept(A a, B b, DS ctx)} / {@code test(A a, B b, DS ctx)}.
 *
 * <p>This family has distinct class names from NCtxConsumer/NCtxPredicate,
 * giving distinct erasure and allowing all four filter/fn forms to coexist:
 * no-ctx single-fact (1 param), ctx-at-end single-fact (CtxLastPredicate1,
 * 2 params), no-ctx all-facts (NCtxPredicateN, N params), and ctx-at-end
 * all-facts (CtxLastPredicateN, N+1 params).
 */
@Permute(varName = "i", from = "1", to = "6", className = "${F}${i}",
         inline = false, keepTemplate = false,
         extraVars = {@PermuteVar(varName = "F", values = {"CtxLastConsumer", "CtxLastPredicate"})},
         macros = {"method=${F == 'CtxLastConsumer' ? 'accept' : 'test'}",
                   "ret=${F == 'CtxLastConsumer' ? 'void' : 'boolean'}"})
@PermuteAnnotation("@FunctionalInterface")
public interface FunctionalTemplate3<
        @PermuteTypeParam(varName = "j", from = "1", to = "${i}", name = "${alpha(j)}") A,
        DS> {

    @PermuteDeclr(type = "${ret}", name = "${method}")
    void accept(@PermuteParam(varName = "j", from = "1", to = "${i}",
                              type = "${alpha(j)}", name = "${lower(j)}") A a,
                DS ctx);
}
