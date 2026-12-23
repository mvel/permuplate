package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteTypeParam;

@Permute(varName = "i", from = "2", to = "10", className = "Callable${i}")
public interface Callable1<@PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {
    void call(
            @PermuteParam(varName = "j", from = "1", to = "${i}", type = "${alpha(j)}", name = "${lower(j)}") A a);
}
