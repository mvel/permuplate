# Permuplate

**Write one class. Generate the rest.**

Java has `Predicate` and `BiPredicate`, and then stops. A library that needs typed tuples, functions or builders of every size ends up with many nearly identical classes, kept in step by hand.

With Permuplate you write one of them in Java and mark the parts that grow. The build generates the others.

Permuplate is part of the [MVEL](https://github.com/mvel/mvel) family. MVEL3 uses it to generate its tuples, functional interfaces and OOPath builders. It does not depend on MVEL and works in any Java project.

- [Website](https://mvel.github.io/permuplate/)
- [Getting started](https://mvel.github.io/permuplate/docs/start/getting-started/)
- [All documentation](https://mvel.github.io/permuplate/docs/)

> **Alpha.** Annotations may still change. Not yet on Maven Central.

## Example

You write one interface:

<!-- sample:apt predicate -->
```java
package demo;

import org.mvel.permuplate.Permute;
import org.mvel.permuplate.PermuteParam;
import org.mvel.permuplate.PermuteTypeParam;

@Permute(varName = "i", from = "2", to = "5", className = "Predicate${i}")
public interface Predicate1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    boolean test(
            @PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a);

    default boolean fails(
            @PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a) {
        return !test(a);
    }
}
```

Permuplate generates `Predicate2` to `Predicate5`. This is `Predicate3`:

<!-- generated predicate Predicate3 -->
```java
public interface Predicate3<A, B, C> {

    boolean test(A a, B b, C c);

    default boolean fails(A a, B b, C c) {
        return !test(a, b, c);
    }
}
```

Nothing marked the call `test(a)`. It became `test(a, b, c)` because calls follow the parameters they use.

## Quick start

Build it into your local Maven repository:

```bash
git clone https://github.com/mvel/permuplate.git
```

```bash
mvn -f permuplate/pom.xml install -DskipTests
```

Then add this to your project:

```xml
<dependency>
  <groupId>org.mvel.permuplate</groupId>
  <artifactId>permuplate-annotations</artifactId>
  <version>1.0.0-alpha1</version>
  <scope>provided</scope>
</dependency>
```

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-compiler-plugin</artifactId>
  <version>3.11.0</version>
  <configuration>
    <annotationProcessorPaths>
      <path>
        <groupId>org.mvel.permuplate</groupId>
        <artifactId>permuplate-processor</artifactId>
        <version>1.0.0-alpha1</version>
      </path>
    </annotationProcessorPaths>
  </configuration>
</plugin>
```

Put the example above in `src/main/java/demo/Predicate1.java` and compile. The results are in `target/generated-sources/annotations`.

[Getting started](https://mvel.github.io/permuplate/docs/start/getting-started/) goes through this step by step. Published packages are covered in [Set up your build](https://mvel.github.io/permuplate/docs/start/setup/).

## APT vs Maven Plugin

| | Annotation processor (APT) | Maven plugin |
|---|---|---|
| Artifact | `permuplate-processor` | `permuplate-maven-plugin` |
| Templates in | `src/main/java` | `src/main/permuplate` |
| Results | separate classes | separate or nested classes |
| Use it for | most families | `inline = true`, `@PermuteSource`, and other plugin-only annotations |

Use one or the other in a module, not both. To move a template from the processor to the plugin, see [Move a template](https://mvel.github.io/permuplate/docs/start/setup/#move-a-template-from-the-processor-to-the-plugin).

## Requirements

Java 17 or later, and Maven. Building Permuplate and running all its tests needs Java 21.

## Contributing

See [Contributing](https://mvel.github.io/permuplate/docs/contributing/). The website is in `index.html` and `_docs`, and its code samples are compiled by the build.

## License

Apache 2.0
