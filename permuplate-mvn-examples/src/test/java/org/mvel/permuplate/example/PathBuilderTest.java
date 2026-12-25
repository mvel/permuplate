package org.mvel.permuplate.example;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Verifies that @PermuteBody(when=...) conditional body selection works
 * in the Maven plugin's generateTopLevel path (inline=false).
 */
public class PathBuilderTest {

    @Test
    public void permuteBodyWhenConditionSelectsCorrectBody() {
        assertEquals("growing-" + 1, new PathBuilder1<>(0).describe());
        assertEquals("growing-" + 2, new PathBuilder2<>(0).describe());
        assertEquals("leaf-" + 3, new PathBuilder3<>(0).describe());
    }

    @Test
    public void typeParametersExpandCorrectly() {
        PathBuilder1<String> pb1 = new PathBuilder1<>(1);
        PathBuilder2<String, Integer> pb2 = new PathBuilder2<>(2);
        PathBuilder3<String, Integer, Double> pb3 = new PathBuilder3<>(3);
        assertEquals(1, pb1.getDepth());
        assertEquals(2, pb2.getDepth());
        assertEquals(3, pb3.getDepth());
    }
}
