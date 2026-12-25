package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteBody;

import org.mvel.permuplate.PermuteTypeParam;

/**
 * Exercises @PermuteReturn(when=...) and @PermuteBody(when=...) on a class
 * with inline=false. Reproduces the scenario from issue #149.
 */
@Permute(varName = "i", from = "1", to = "3", className = "PathBuilder${i}",
         inline = false, keepTemplate = false)
public class PathBuilder1<@PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    private final int depth;

    public PathBuilder1(int depth) {
        this.depth = depth;
    }

    public int getDepth() {
        return depth;
    }

    @PermuteBody(when = "i < 3",
                 body = "{ return \"growing-\" + ${i}; }")
    @PermuteBody(when = "i == 3",
                 body = "{ return \"leaf-\" + ${i}; }")
    public String describe() {
        return "template";
    }
}
