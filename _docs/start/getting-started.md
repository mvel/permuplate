---
title: Getting started
section: start
order: 1
description: From an empty Maven project to a generated family of predicates, in about ten minutes.
---

By the end of this page you will have written one small interface and used `Predicate2` to `Predicate5`, which you did not write.

You need Java 17 or later and Maven.

## 1. Get Permuplate

<!-- unreleased -->
Permuplate is an alpha release and is not on Maven Central. The quickest way to try it is to build it into your local Maven repository:

```bash
git clone https://github.com/mvel/permuplate.git
```

```bash
mvn -f permuplate/pom.xml install -DskipTests
```

That installs version `PERMUPLATE_VERSION`. To use the published packages instead, see [Set up your build](setup.md).
<!-- /unreleased -->
<!-- released
There is nothing to install: Maven downloads Permuplate from Maven Central. The latest release is `PERMUPLATE_VERSION`, an alpha.
-->

## 2. Create a project

Make a new folder with this `pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>demo</groupId>
  <artifactId>predicates</artifactId>
  <version>1</version>

  <properties>
    <maven.compiler.release>17</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <permuplate.version>PERMUPLATE_VERSION</permuplate.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.mvel.permuplate</groupId>
      <artifactId>permuplate-annotations</artifactId>
      <version>${permuplate.version}</version>
      <scope>provided</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.11.0</version>
        <configuration>
          <annotationProcessorPaths>
            <path>
              <groupId>org.mvel.permuplate</groupId>
              <artifactId>permuplate-processor</artifactId>
              <version>${permuplate.version}</version>
            </path>
          </annotationProcessorPaths>
        </configuration>
      </plugin>
    </plugins>
  </build>
</project>
```

Permuplate is [not a runtime dependency](setup.md#not-a-runtime-dependency). The compiler drops the annotations, so they have `provided` scope and never reach your application.

## 3. Write one interface by hand

`java.util.function` has `Predicate` and `BiPredicate`, and stops there. Start with an ordinary one-argument version, in `src/main/java/demo/Predicate1.java`:

```java
package demo;

public interface Predicate1<A> {
    boolean test(A a);

    default boolean fails(A a) {
        return !test(a);
    }
}
```

## 4. Turn it into a template

Now say which parts grow. Replace the file with this:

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

It is still the same interface, and it still compiles as `Predicate1`. The annotations add three instructions:

- **`@Permute`**: make one copy for each `i` from 2 to 5, and call it `Predicate${i}`.
- **`@PermuteTypeParam`**: replace the type parameter `A` with `A`, `B`, `C`… up to the `i`th letter.
- **`@PermuteParam`**: replace the parameter `A a` with `A a, B b, C c`… in the same way.

`${…}` holds an expression. `alpha(k)` is the `k`th capital letter and `lower(k)` the `k`th small one.

## 5. Use what was generated

Add `src/main/java/demo/Main.java`:

<!-- sample:apt predicate -->
```java
package demo;

public class Main {
    public static void main(String[] args) {
        Predicate3<String, Integer, Boolean> eligible =
                (name, age, active) -> active && age >= 18 && !name.isBlank();

        System.out.println(eligible.test("Ada", 36, true));
        System.out.println(eligible.fails("Ada", 12, true));
    }
}
```

Compile and run it:

```bash
mvn -q compile
```

```bash
java -cp target/classes demo.Main
```

It prints `true` twice.

## 6. Look at the result

Open `target/generated-sources/annotations/demo/Predicate3.java`:

<!-- generated predicate Predicate3 -->
```java
public interface Predicate3<A, B, C> {

    boolean test(A a, B b, C c);

    default boolean fails(A a, B b, C c) {
        return !test(a, b, c);
    }
}
```

Look at the last line. You wrote `test(a)` and nothing marked it, yet it became `test(a, b, c)`. When Permuplate expands a parameter, it also expands every call in that method that passes it on.

The generated files live under `target/`, so there is nothing to commit. To go up to eight arguments, change `to = "5"` to `to = "8"`.

## Where next

- [Core concepts](concepts.md): the handful of ideas behind every template.
- [Set up your build](setup.md): the published packages, and the Maven plugin.
- [How-to guides](../README.md#how-to-guides): tuples, builders, overloads and more.
