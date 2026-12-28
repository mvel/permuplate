package org.mvel.permuplate;

import static com.google.common.truth.Truth.assertThat;
import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.maven.project.MavenProject;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mvel.permuplate.core.EvaluationContext;
import org.mvel.permuplate.core.PermuteConfig;
import org.mvel.permuplate.maven.PermuteMojo;
import org.mvel.permuplate.processor.PermuteProcessor;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;

/**
 * Values given a name outside the template ({@code -Dpermuplate.max=4},
 * {@code -Apermuplate.max=4}) or in {@code strings}, used as range bounds. The name
 * {@code max} is deliberate: it is also a built-in function.
 */
public class NamedValuesTest {

    private static final String PROPERTY = "permuplate.max";

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @After
    public void clearProperty() {
        System.clearProperty(PROPERTY);
    }

    private static String template(String to, String extra) {
        return "package demo;\n"
                + "import org.mvel.permuplate.*;\n"
                + "@Permute(varName = \"i\", from = \"2\", to = \"" + to + "\", className = \"Box${i}\"" + extra + ")\n"
                + "public class Box1 {}\n";
    }

    private static List<String> apt(String source, String... options) {
        Compilation compilation = javac().withProcessors(new PermuteProcessor()).withOptions((Object[]) options)
                .compile(JavaFileObjects.forSourceString("demo.Box1", source));
        assertThat(compilation).succeeded();
        return compilation.generatedSourceFiles().stream()
                .map(f -> f.getName().replaceAll(".*/|\\.java$", "")).sorted().collect(Collectors.toList());
    }

    @Test
    public void processorOption() {
        assertThat(apt(template("${max}", ""), "-Apermuplate.max=4")).containsExactly("Box2", "Box3", "Box4");
    }

    @Test
    public void systemPropertyInProcessor() {
        System.setProperty(PROPERTY, "3");
        assertThat(apt(template("${max}", ""))).containsExactly("Box2", "Box3");
    }

    @Test
    public void processorOptionWinsOverSystemProperty() {
        System.setProperty(PROPERTY, "9");
        assertThat(apt(template("${max}", ""), "-Apermuplate.max=3")).containsExactly("Box2", "Box3");
    }

    @Test
    public void stringsWinOverProcessorOption() {
        assertThat(apt(template("${max}", ", strings = {\"max=3\"}"), "-Apermuplate.max=9"))
                .containsExactly("Box2", "Box3");
    }

    /** Text would be joined here: "3" + 1 is "31". */
    @Test
    public void namedNumberIsAdded() {
        assertThat(apt(template("${max + 1}", ", strings = {\"max=3\"}"))).containsExactly("Box2", "Box3", "Box4");
    }

    @Test
    public void nameAndFunctionInOneExpression() {
        assertThat(apt(template("${max(max, 2)}", ", strings = {\"max=3\"}"))).containsExactly("Box2", "Box3");
    }

    @Test
    public void textThatLooksLikeACallIsLeftAlone() {
        EvaluationContext ctx = new EvaluationContext(Map.of("max", 3));
        assertThat(ctx.evaluate("${'max(1)' + max(max, 2)}")).isEqualTo("max(1)3");
        assertThat(ctx.evaluateBoolean("max(max, 2) == 3")).isTrue();
    }

    /** Only plain whole numbers change type; everything else stays the text that was written. */
    @Test
    public void otherValuesStayText() {
        PermuteConfig config = new PermuteConfig("i", "1", "1", "X${i}",
                new String[] { "a=007", "b=1.5", "c=Foo", "d=-2", "e=99999999999", "f=0" }, null, false, false);
        assertThat(PermuteConfig.buildAllCombinations(config).get(0)).containsExactly(
                "i", 1, "a", "007", "b", "1.5", "c", "Foo", "d", -2, "e", "99999999999", "f", 0);
    }

    @Test
    public void systemPropertyInPluginTopLevel() throws Exception {
        assertThat(plugin(template("${max}", ""), "Box1")).containsExactly("Box2.java", "Box3.java", "Box4.java");
    }

    @Test
    public void systemPropertyInPluginNested() throws Exception {
        String nested = "package demo;\n"
                + "import org.mvel.permuplate.*;\n"
                + "public class Boxes {\n"
                + "  @Permute(varName = \"i\", from = \"2\", to = \"${max}\", className = \"Box${i}\", inline = true)\n"
                + "  public static class Box1 {}\n"
                + "}\n";
        assertThat(plugin(nested, "Boxes")).containsExactly("Boxes.java");
        String out = Files.readString(tmp.getRoot().toPath().resolve("out/demo/Boxes.java"));
        assertThat(out).contains("class Box4");
        assertThat(out).doesNotContain("class Box5");
    }

    @Test
    public void systemPropertyInPluginMethod() throws Exception {
        String method = "package demo;\n"
                + "import org.mvel.permuplate.*;\n"
                + "public class Boxes {\n"
                + "  @Permute(varName = \"i\", from = \"2\", to = \"${max}\", className = \"Boxed\")\n"
                + "  @PermuteDeclr(type = \"void\", name = \"box${i}\")\n"
                + "  public void box1() {}\n"
                + "}\n";
        assertThat(plugin(method, "Boxes")).containsExactly("Boxed.java");
        assertThat(Files.readString(tmp.getRoot().toPath().resolve("out/demo/Boxed.java"))).contains("box4");
    }

    /** Runs the Maven plugin with {@code -Dpermuplate.max=4}; returns the generated file names. */
    private List<String> plugin(String source, String name) throws Exception {
        System.setProperty(PROPERTY, "4");
        boolean inline = source.contains("inline = true");
        Path sources = tmp.newFolder("src").toPath();
        Path templates = tmp.newFolder("templates").toPath();
        Path out = tmp.newFolder("out").toPath();
        Path pkg = Files.createDirectories((inline ? templates : sources).resolve("demo"));
        Files.writeString(pkg.resolve(name + ".java"), source);
        PermuteMojo mojo = new PermuteMojo();
        set(mojo, "sourceDirectory", sources.toFile());
        set(mojo, "templateDirectory", templates.toFile());
        set(mojo, "outputDirectory", out.toFile());
        set(mojo, "project", new MavenProject());
        mojo.execute();
        try (Stream<Path> files = Files.walk(out)) {
            return files.filter(Files::isRegularFile).map(f -> f.getFileName().toString()).sorted()
                    .collect(Collectors.toList());
        }
    }

    private static void set(Object target, String field, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }
}
