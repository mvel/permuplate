package org.mvel.permuplate.example;

import java.util.List;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteDeclr;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteTypeParam;

@Permute(varName = "i", from = "3", to = "3", className = "DualForEach${i}")
public class DualForEach2<A, @PermuteTypeParam(varName = "k", from = "2", to = "${i}", name = "${alpha(k)}") B> {

    private @PermuteDeclr(type = "Callable${i}<${typeArgList(1,i,'alpha')}>", name = "c${i}") Callable2<A, B> c2;
    private @PermuteDeclr(type = "List<${alpha(i)}>") List<B> first;
    private @PermuteDeclr(type = "List<${alpha(i)}>") List<B> second;

    public void process(
            @PermuteParam(varName = "j", from = "1", to = "${i-1}", type = "${alpha(j)}", name = "${lower(j)}") A a) {
        for (@PermuteDeclr(type = "${alpha(i)}", name = "${lower(i)}")
        B b : first) {
            c2.call(a, b);
        }
        for (@PermuteDeclr(type = "${alpha(i)}", name = "${lower(i)}")
        B b : second) {
            c2.call(a, b);
        }
    }
}
