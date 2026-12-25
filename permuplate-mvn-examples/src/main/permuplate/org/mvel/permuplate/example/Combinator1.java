package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteBody;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteReturn;
import org.mvel.permuplate.PermuteTypeParam;

/**
 * Exercises @PermuteBody and @PermuteReturn on interface default methods
 * via the Maven plugin generateTopLevel path (inline=false).
 */
@Permute(varName = "i", from = "2", to = "3", className = "Combinator${i}",
         inline = false, keepTemplate = false)
public interface Combinator1<@PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    int arity();

    @PermuteBody(body = "{ return ${i}; }")
    default int generatedArity() {
        return 1;
    }

    @PermuteReturn(className = "Combinator${i}", typeArgs = "typeArgList(1, i, 'alpha')")
    default Combinator1<A> self() {
        return this;
    }
}
