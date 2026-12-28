---
title: Contributing
section: contributing
order: 1
permalink: /docs/contributing/
description: Build the project, run the tests, and find your way around the code.
---

## Build and test

You need Java 21 and Maven to run every test:

```bash
mvn clean install
```

The IntelliJ plugin is a separate Gradle build that needs Java 17. Run it after the Maven build, in `permuplate-intellij-plugin`:

```bash
./gradlew test
```

## Where things are

| Module | Contents |
|---|---|
| `permuplate-annotations` | The annotations. No dependencies |
| `permuplate-core` | The transformations, shared by both modes |
| `permuplate-processor` | The annotation processor |
| `permuplate-maven-plugin` | The Maven plugin and nested generation |
| `permuplate-ide-support` | Matching and renaming of annotation strings |
| `permuplate-tests` | Tests that compile templates and check the results |
| `permuplate-apt-examples`, `permuplate-mvn-examples` | Working examples for each mode |
| `permuplate-intellij-plugin` | The IntelliJ plugin |

For how a template becomes a class, read [Architecture](../../ARCHITECTURE.md). Reasons for less obvious choices are in [DECISIONS.md](https://github.com/mvel/permuplate/blob/main/DECISIONS.md) and the [decision records](https://github.com/mvel/permuplate/tree/main/docs/adr).

## Change the documentation

These pages are in `_docs`, and the home page is `index.html`. Preview the site with:

```bash
bundle exec jekyll serve
```

Link between pages with relative links to the `.md` file, such as `../how-to/tuples.md`. They work on GitHub, and the build turns them into website links.

Write `PERMUPLATE_VERSION` where the version belongs. The site build replaces it with the latest release on Maven Central, or with the version in the root `pom.xml` if there is none. Text that depends on this goes between comments, explained in `_plugins/permuplate_version.rb`.

Code samples are tested. `DocumentationSamplesTest` runs every marked sample through Permuplate, compiles it, and compares generated code with what the page shows. Put a comment on the line above a code block to mark it:

| Comment | Meaning |
|---|---|
| `sample:apt NAME` | A source file for the annotation processor |
| `sample:plugin NAME` | A source file for the Maven plugin |
| `sample:statements NAME` | Statements that must compile against it |
| `generated NAME Type` | Must appear in the generated file `Type.java` |

Each is written as an HTML comment. Blocks on one page with the same name are compiled together. A line holding only `// ...` in a generated block stands for anything.

If you add an annotation, add it to [Annotations](../reference/annotations.md) too, including the table of modes. A new page needs a line in `_docs/README.md` as well as its own header.
