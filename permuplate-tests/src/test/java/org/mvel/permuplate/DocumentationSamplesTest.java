package org.mvel.permuplate;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import org.apache.maven.project.MavenProject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mvel.permuplate.maven.PermuteMojo;
import org.mvel.permuplate.processor.PermuteProcessor;

/**
 * Keeps the published documentation true: every marked code block on the web site and in
 * the README is run through Permuplate and compiled, and every "generated" block is
 * compared with what Permuplate really produced.
 *
 * <p>
 * A code block is marked by an HTML comment on the line before it. Blocks on one page that
 * share a name belong to one small project:
 *
 * <ul>
 * <li>{@code <!-- sample:apt NAME -->} — a source file, processed by the annotation processor</li>
 * <li>{@code <!-- sample:plugin NAME -->} — a template, processed by the Maven plugin</li>
 * <li>{@code <!-- sample:statements NAME -->} — statements; wrapped in a method and compiled</li>
 * <li>{@code <!-- generated NAME Type -->} — an excerpt of the generated {@code Type.java}.
 * White space is ignored; a line holding only {@code // ...} stands for anything</li>
 * <li>{@code <!-- hidden:KIND NAME} … {@code -->} — supporting code readers do not see</li>
 * </ul>
 *
 * <p>
 * A block without a {@code package} gets {@code package demo;} and the Permuplate imports.
 */
@RunWith(Parameterized.class)
public class DocumentationSamplesTest {

    private static final Pattern BLOCK = Pattern.compile(
            "<!-- hidden:(apt|plugin|statements) (\\S+)\\n(.*?)-->"
                    + "|<!-- (?:sample:(apt|plugin|statements) (\\S+)|generated (\\S+) (\\S+)) -->\\s*"
                    + "(?:```java\\n(.*?)\\n[ ]*```|<pre><code[^>]*>(.*?)</code></pre>)",
            Pattern.DOTALL);

    /** Any comment that looks like a marker — used to catch markers {@link #BLOCK} did not match. */
    private static final Pattern MARKER = Pattern.compile("<!-- (?:sample|generated|hidden)\\b");

    private static final Pattern TYPE_NAME = Pattern.compile(
            "(?m)^(?:public |abstract |final |sealed |non-sealed |static )*(?:class|interface|enum|record) (\\w+)");

    @Parameterized.Parameters(name = "{0}")
    public static List<Object[]> projects() throws IOException {
        Path root = Path.of("..").toAbsolutePath().normalize();
        List<Path> pages = new ArrayList<>(List.of(root.resolve("README.md"), root.resolve("index.html")));
        try (Stream<Path> docs = Files.walk(root.resolve("_docs"))) {
            docs.filter(p -> p.toString().endsWith(".md")).sorted().forEach(pages::add);
        }
        Map<String, Sample> samples = new LinkedHashMap<>();
        for (Path page : pages) {
            String text = Files.readString(page).replace("\r\n", "\n");
            String pageName = root.relativize(page).toString();
            int found = 0;
            Matcher m = BLOCK.matcher(text);
            while (m.find()) {
                found++;
                boolean hidden = m.group(1) != null;
                String kind = hidden ? m.group(1) : m.group(4);
                String name = hidden ? m.group(2) : kind != null ? m.group(5) : m.group(6);
                String code = hidden ? m.group(3) : m.group(8) != null ? m.group(8) : unescape(m.group(9));
                Sample sample = samples.computeIfAbsent(pageName + " [" + name + "]", k -> new Sample());
                if (kind == null) {
                    sample.expected.add(Map.entry(m.group(7), code));
                } else if (kind.equals("statements")) {
                    sample.sources.add("public class Usage" + sample.sources.size()
                            + " { static void use() throws Exception {\n" + code + "\n} }");
                } else {
                    sample.sources.add(code);
                    sample.plugin |= kind.equals("plugin");
                }
            }
            long markers = MARKER.matcher(text).results().count();
            if (markers != found) {
                throw new IllegalStateException(pageName + ": " + markers + " sample markers but " + found
                        + " readable blocks — a marker must be followed directly by its code block");
            }
        }
        return samples.entrySet().stream().map(e -> new Object[] { e.getKey(), e.getValue() })
                .collect(Collectors.toList());
    }

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final String name;
    private final Sample sample;

    public DocumentationSamplesTest(String name, Sample sample) {
        this.name = name;
        this.sample = sample;
    }

    @Test
    public void compilesAndGeneratesWhatThePageShows() throws Exception {
        Path sources = tmp.newFolder("src").toPath();
        Path templates = tmp.newFolder("templates").toPath();
        Path generated = tmp.newFolder("generated").toPath();
        Path classes = tmp.newFolder("classes").toPath();

        for (String code : sample.sources) {
            boolean template = sample.plugin && code.contains("@Permute");
            Matcher type = TYPE_NAME.matcher(code);
            assertWithMessage("%s: no top-level type found in:\n%s", name, code).that(type.find()).isTrue();
            // A public type names the file; otherwise the first type does.
            Matcher publicType = Pattern.compile(
                    "(?m)^public (?:abstract |final |sealed )*(?:class|interface|enum|record) (\\w+)").matcher(code);
            String fileName = publicType.find() ? publicType.group(1) : type.group(1);
            String source = code.contains("package ") ? code
                    : "package demo;\nimport org.mvel.permuplate.*;\nimport java.util.*;\n"
                            + "import java.util.function.Consumer;\n" + code;
            Files.writeString((template ? templates : sources).resolve(fileName + ".java"), source);
        }

        if (sample.plugin) {
            runPlugin(sources, templates, generated);
        }

        List<Path> toCompile = javaFiles(sources);
        if (sample.plugin) {
            toCompile.addAll(javaFiles(generated));
        }
        String errors = compile(toCompile, generated, classes);
        String output = Stream.concat(javaFiles(generated).stream(), Stream.<Path> empty())
                .map(DocumentationSamplesTest::read).collect(Collectors.joining("\n"));
        assertWithMessage("%s does not compile:\n%s\n--- generated ---\n%s", name, errors, output)
                .that(errors).isEmpty();

        for (Map.Entry<String, String> expected : sample.expected) {
            Path file = javaFiles(generated).stream()
                    .filter(p -> p.getFileName().toString().equals(expected.getKey() + ".java"))
                    .findFirst().orElseThrow(() -> new AssertionError(name + ": " + expected.getKey()
                            + ".java was not generated"));
            String actual = read(file);
            String squeezed = actual.replaceAll("\\s+", "");
            int from = 0;
            for (String part : expected.getValue().split("(?m)^\\s*// \\.\\.\\.\\s*$")) {
                String wanted = part.replaceAll("\\s+", "");
                int at = squeezed.indexOf(wanted, from);
                assertWithMessage("%s: the page shows\n%s\nbut %s.java is\n%s", name, part, expected.getKey(), actual)
                        .that(at).isAtLeast(0);
                from = at + wanted.length();
            }
        }
    }

    private static void runPlugin(Path sources, Path templates, Path output) throws Exception {
        PermuteMojo mojo = new PermuteMojo();
        set(mojo, "sourceDirectory", sources.toFile());
        set(mojo, "templateDirectory", templates.toFile());
        set(mojo, "outputDirectory", output.toFile());
        set(mojo, "project", new MavenProject());
        mojo.execute();
    }

    private static void set(Object target, String field, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }

    private String compile(List<Path> files, Path generated, Path classes) throws IOException {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fm = javac.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            List<String> options = new ArrayList<>(List.of("-d", classes.toString(), "-s", generated.toString(),
                    "-classpath", System.getProperty("java.class.path")));
            if (sample.plugin) {
                options.add("-proc:none");
            }
            JavaCompiler.CompilationTask task = javac.getTask(null, fm, diagnostics, options, null,
                    fm.getJavaFileObjectsFromPaths(files));
            if (!sample.plugin) {
                task.setProcessors(List.of(new PermuteProcessor()));
            }
            task.call();
        }
        return diagnostics.getDiagnostics().stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
                .map(Object::toString).collect(Collectors.joining("\n"));
    }

    private static List<Path> javaFiles(Path dir) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(p -> p.toString().endsWith(".java")).sorted()
                    .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static String unescape(String html) {
        return html.replaceAll("</?span[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }

    private static final class Sample {
        final List<String> sources = new ArrayList<>();
        final List<Map.Entry<String, String>> expected = new ArrayList<>();
        boolean plugin;
    }
}
