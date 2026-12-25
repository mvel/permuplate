package org.mvel.permuplate;

import static com.google.common.truth.Truth.assertThat;
import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.mvel.permuplate.ProcessorTestSupport.sourceOf;

import org.junit.Test;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.Compiler;
import com.google.testing.compile.JavaFileObjects;

import org.mvel.permuplate.processor.PermuteProcessor;

public class InterfaceDefaultMethodTest {

    @Test
    public void testPermuteBodyOnInterfaceDefaultMethod() {
        var source = JavaFileObjects.forSourceString(
                "io.permuplate.example.Holder1",
                """
                        package io.permuplate.example;
                        import org.mvel.permuplate.Permute;
                        import org.mvel.permuplate.PermuteBody;
                        @Permute(varName="i", from="2", to="3", className="Holder${i}")
                        public interface Holder1 {
                            void doSomething();

                            @PermuteBody(body = "{ return ${i}; }")
                            default int arity() {
                                return 1;
                            }
                        }
                        """);
        Compilation compilation = Compiler.javac()
                .withProcessors(new PermuteProcessor())
                .compile(source);

        assertThat(compilation).succeeded();

        String src2 = sourceOf(compilation
                .generatedSourceFile("io.permuplate.example.Holder2").orElseThrow());
        System.out.println("=== Generated Holder2 ===");
        System.out.println(src2);
        assertThat(src2).contains("return 2");
        assertThat(src2).doesNotContain("return 1");
        assertThat(src2).doesNotContain("@PermuteBody");
    }

    @Test
    public void testPermuteReturnOnInterfaceDefaultMethod() {
        var source = JavaFileObjects.forSourceString(
                "io.permuplate.example.Mapper1",
                """
                        package io.permuplate.example;
                        import org.mvel.permuplate.Permute;
                        import org.mvel.permuplate.PermuteReturn;
                        import org.mvel.permuplate.PermuteTypeParam;
                        @Permute(varName="i", from="2", to="3", className="Mapper${i}")
                        public interface Mapper1<@PermuteTypeParam(varName="k", from="1", to="${i}", name="${alpha(k)}") A> {
                            @PermuteReturn(className = "Mapper${i}", typeArgs = "typeArgList(1, i, 'alpha')")
                            default Mapper1<A> self() {
                                return this;
                            }
                        }
                        """);
        Compilation compilation = Compiler.javac()
                .withProcessors(new PermuteProcessor())
                .compile(source);

        assertThat(compilation).succeeded();

        String src2 = sourceOf(compilation
                .generatedSourceFile("io.permuplate.example.Mapper2").orElseThrow());
        System.out.println("=== Generated Mapper2 ===");
        System.out.println(src2);
        assertThat(src2).contains("Mapper2<A, B>");
    }

    @Test
    public void testPermuteReturnAndBodyWithMethodTypeParam() {
        var source = JavaFileObjects.forSourceString(
                "io.permuplate.example.Func1",
                """
                        package io.permuplate.example;
                        import org.mvel.permuplate.Permute;
                        import org.mvel.permuplate.PermuteReturn;
                        import org.mvel.permuplate.PermuteBody;
                        import org.mvel.permuplate.PermuteParam;
                        import org.mvel.permuplate.PermuteTypeParam;
                        import org.mvel.permuplate.PermuteDeclr;
                        @Permute(varName="i", from="2", to="3", className="Func${i}")
                        public interface Func1<@PermuteTypeParam(varName="k", from="1", to="${i}", name="${alpha(k)}") A, R> {
                            @PermuteDeclr(type = "R", name = "apply")
                            R apply(@PermuteParam(varName="k", from="1", to="${i}",
                                                   type="${alpha(k)}", name="${lower(k)}") A a);

                            @PermuteReturn(className = "Func${i}",
                                           typeArgs = "typeArgList(1, i, 'alpha') + ', V'")
                            @PermuteBody(body = "{ return null; }")
                            default <V> Func1<A, V> andThen(Func1<? super R, ? extends V> after) {
                                return null;
                            }
                        }
                        """);
        Compilation compilation = Compiler.javac()
                .withProcessors(new PermuteProcessor())
                .compile(source);

        assertThat(compilation).succeeded();

        String src2 = sourceOf(compilation
                .generatedSourceFile("io.permuplate.example.Func2").orElseThrow());
        System.out.println("=== Generated Func2 ===");
        System.out.println(src2);
        // @PermuteReturn should change return type from Func1<A,V> to Func2<A,B,V>
        assertThat(src2).contains("Func2<A, B, V>");
        // @PermuteBody should replace the body
        assertThat(src2).contains("return null");
        assertThat(src2).doesNotContain("@PermuteReturn");
        assertThat(src2).doesNotContain("@PermuteBody");
    }
}
