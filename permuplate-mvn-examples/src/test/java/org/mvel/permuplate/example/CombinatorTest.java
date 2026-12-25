package org.mvel.permuplate.example;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Verifies that @PermuteBody and @PermuteReturn on interface default methods
 * are correctly processed by the Maven plugin's generateTopLevel path.
 */
public class CombinatorTest {

    @Test
    public void permuteBodyProcessedOnDefaultMethod() {
        Combinator2<String, Integer> c2 = new Combinator2<>() {
            @Override
            public int arity() { return -1; }
        };
        assertEquals(2, c2.generatedArity());

        Combinator3<String, Integer, Double> c3 = new Combinator3<>() {
            @Override
            public int arity() { return -1; }
        };
        assertEquals(3, c3.generatedArity());
    }

    @Test
    public void permuteReturnProcessedOnDefaultMethod() {
        Combinator2<String, Integer> c2 = new Combinator2<>() {
            @Override
            public int arity() { return -1; }
        };
        Combinator2<String, Integer> self2 = c2.self();
        assertEquals(c2, self2);

        Combinator3<String, Integer, Double> c3 = new Combinator3<>() {
            @Override
            public int arity() { return -1; }
        };
        Combinator3<String, Integer, Double> self3 = c3.self();
        assertEquals(c3, self3);
    }
}
