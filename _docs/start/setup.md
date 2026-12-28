---
title: Set up your build
section: start
order: 3
description: Published packages, the annotation processor, the Maven plugin, and how to choose.
---

## Which one do I want?

Use the **annotation processor** unless one of these is true:

- You want the results *nested* inside one class, such as `Tuples.Tuple3`.
- You want one family built from another: builders for generated records, or wrappers for generated interfaces.
- You need the template itself to stay out of your compiled code.
- You need another [plugin-only annotation](../reference/annotations.md#which-mode).

Then use the **Maven plugin**. Use one or the other in a module, never both: they would each generate the same classes.

Permuplate supports Maven builds. The annotation processor is a standard one, so other build tools should be able to run it, but we do not test that.

## Get the artifacts

<!-- released
### From Maven Central

The latest release is `PERMUPLATE_VERSION`. No repository settings are needed.
-->

### From GitHub Packages

Published versions are also listed on [GitHub Packages](https://github.com/orgs/mvel/packages?repo_name=permuplate). GitHub asks you to log in even to download public packages. Create a personal access token with the `read:packages` scope and put it in `~/.m2/settings.xml`:

```xml
<settings>
  <servers>
    <server>
      <id>permuplate</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_TOKEN</password>
    </server>
  </servers>
</settings>
```

Then add the repository to your `pom.xml`. The `id` must match:

```xml
<repositories>
  <repository>
    <id>permuplate</id>
    <url>https://maven.pkg.github.com/mvel/permuplate</url>
  </repository>
</repositories>

<!-- Only for the Maven plugin -->
<pluginRepositories>
  <pluginRepository>
    <id>permuplate</id>
    <url>https://maven.pkg.github.com/mvel/permuplate</url>
  </pluginRepository>
</pluginRepositories>
```

### From source

Clone the repository and run `mvn install -DskipTests`. The version is the one in the root `pom.xml`, which may be newer than the latest release.

## Set the version

The examples below use one property for the version:

```xml
<properties>
  <permuplate.version>PERMUPLATE_VERSION</permuplate.version>
</properties>
```

## Not a runtime dependency

Permuplate is needed only while your code compiles:

- The annotations exist only in source code. The compiler drops them, so no class file mentions Permuplate.
- The annotation processor and the Maven plugin run during the build and are never on your class path.

This is why `permuplate-annotations` has `provided` scope below. Maven then leaves it out of your application, and users of your library do not download it.

## Annotation processor

```xml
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
```

If you already list other processors there, such as Lombok, add Permuplate next to them.

Templates go in `src/main/java` with your other code. Results appear in `target/generated-sources/annotations`.

## Maven plugin

```xml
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
      <groupId>org.mvel.permuplate</groupId>
      <artifactId>permuplate-maven-plugin</artifactId>
      <version>${permuplate.version}</version>
      <executions>
        <execution>
          <goals><goal>generate</goal></goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

Do not also add `permuplate-processor`. Put templates in `src/main/permuplate`, using the same package folders as `src/main/java`. Results appear in `target/generated-sources/permuplate`, and the plugin adds that folder to the compile path.

In IntelliJ, right-click `src/main/permuplate` and choose **Mark Directory as → Sources Root** to get navigation there. All settings are in [Maven plugin configuration](../reference/maven-plugin.md).

## Move a template from the processor to the plugin

1. Swap the build configuration as above, and remove `permuplate-processor` from `annotationProcessorPaths`.
2. Move the template file to the same package under `src/main/permuplate`.
3. If you use the template class itself, add `keepTemplate = true` to `@Permute`. Unlike with the processor, it is otherwise dropped, because the file is no longer compiled.
4. Add `inline = true` if you want the results nested. The template must then be a nested static class.

Templates that need nothing special can stay in `src/main/java`; the plugin reads that folder too.
