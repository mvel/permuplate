package org.mvel.permuplate.example;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteParam;

/**
 * Template that generates Callable2 through Callable5 via the Maven plugin.
 */
@Permute(varName = "i", from = "2", to = "5", className = "Callable${i}")
public interface Callable1 {
    void call(
            @PermuteParam(varName = "j", from = "1", to = "${i}", type = "Object", name = "o${j}") Object o1);
}
