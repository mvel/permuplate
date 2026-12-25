package org.mvel.permuplate;

import static com.google.common.truth.Truth.assertThat;
import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.mvel.permuplate.ProcessorTestSupport.sourceOf;

import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.google.testing.compile.Compilation;
import com.google.testing.compile.Compiler;
import com.google.testing.compile.JavaFileObjects;

import org.mvel.permuplate.core.PermuteConfig;
import org.mvel.permuplate.core.PermuteVarConfig;
import org.mvel.permuplate.maven.InlineGenerator;
import org.mvel.permuplate.processor.PermuteProcessor;

public class PermuteOmitTest {

    // =========================================================================
    // APT mode
    // =========================================================================

    @Test
    public void testAptOmitAtTerminalArity() {
        var template = JavaFileObjects.forSourceString(
                "org.mvel.permuplate.example.PathT",
                """
                        package org.mvel.permuplate.example;
                        import org.mvel.permuplate.Permute;
                        import org.mvel.permuplate.PermuteOmit;
                        @Permute(varName="i", from="1", to="4", className="Path${i}")
                        public class PathT {
                            @PermuteOmit(when="i == 4")
                            public Object next() { return null; }
                            public void execute() {}
                        }
                        """);

        Compilation compilation = Compiler.javac()
                .withProcessors(new PermuteProcessor())
                .compile(template);

        assertThat(compilation).succeeded();

        // Path1–3: next() present
        String src1 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Path1").orElseThrow());
        assertThat(src1).contains("next()");
        assertThat(src1).contains("execute()");
        assertThat(src1).doesNotContain("PermuteOmit");

        String src2 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Path2").orElseThrow());
        assertThat(src2).contains("next()");

        String src3 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Path3").orElseThrow());
        assertThat(src3).contains("next()");

        // Path4: next() omitted, execute() stays
        String src4 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Path4").orElseThrow());
        assertThat(src4).doesNotContain("next(");
        assertThat(src4).contains("execute()");
    }

    @Test
    public void testAptOmitWithRangeCondition() {
        // Omit method for i > 2 — only Path1 and Path2 have the method
        var template = JavaFileObjects.forSourceString(
                "org.mvel.permuplate.example.RangeT",
                """
                        package org.mvel.permuplate.example;
                        import org.mvel.permuplate.Permute;
                        import org.mvel.permuplate.PermuteOmit;
                        @Permute(varName="i", from="1", to="4", className="Range${i}")
                        public class RangeT {
                            @PermuteOmit(when="i > 2")
                            public void optional() {}
                            public void always() {}
                        }
                        """);

        Compilation compilation = Compiler.javac()
                .withProcessors(new PermuteProcessor())
                .compile(template);

        assertThat(compilation).succeeded();

        // Range1–2: optional() present
        String src1 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Range1").orElseThrow());
        assertThat(src1).contains("optional()");
        assertThat(src1).contains("always()");

        String src2 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Range2").orElseThrow());
        assertThat(src2).contains("optional()");

        // Range3–4: optional() omitted
        String src3 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Range3").orElseThrow());
        assertThat(src3).doesNotContain("optional(");
        assertThat(src3).contains("always()");

        String src4 = sourceOf(compilation
                .generatedSourceFile("org.mvel.permuplate.example.Range4").orElseThrow());
        assertThat(src4).doesNotContain("optional(");
        assertThat(src4).contains("always()");
    }

    // =========================================================================
    // Inline mode
    // =========================================================================

    private static String generateInline(String source, String templateClassName,
            String varName, int from, int to, String classNameTemplate, int forI) {
        CompilationUnit cu = StaticJavaParser.parse(source);
        ClassOrInterfaceDeclaration template = cu.findFirst(
                ClassOrInterfaceDeclaration.class,
                c -> c.getNameAsString().equals(templateClassName)).orElseThrow();
        PermuteConfig config = new PermuteConfig(varName, String.valueOf(from), String.valueOf(to), classNameTemplate,
                new String[0], new PermuteVarConfig[0], true, false);
        CompilationUnit output = InlineGenerator.generate(cu, template,
                config, List.of(Map.of(varName, forI)));
        return output.toString();
    }

    @Test
    public void testInlineOmitAtTerminalArity() {
        String template = """
                package com.example;
                import org.mvel.permuplate.PermuteOmit;
                public class Parent {
                    public static class Step1 {
                        @PermuteOmit(when="i == 3")
                        public Object next() { return null; }
                        public void execute() {}
                    }
                }
                """;

        // i=1: next() present
        String out1 = generateInline(template, "Step1", "i", 1, 3, "Step${i}", 1);
        assertThat(out1).contains("next()");
        assertThat(out1).contains("execute()");

        // i=2: next() present
        String out2 = generateInline(template, "Step1", "i", 1, 3, "Step${i}", 2);
        assertThat(out2).contains("next()");

        // i=3: next() omitted
        String out3 = generateInline(template, "Step1", "i", 1, 3, "Step${i}", 3);
        assertThat(out3).doesNotContain("next(");
        assertThat(out3).contains("execute()");
    }
}
