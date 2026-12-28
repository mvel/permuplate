---
title: IDE support
section: reference
order: 4
description: What works in any IDE, and what the IntelliJ plugin adds.
---

## In any IDE

An annotation-processor template is an ordinary Java file in `src/main/java`. Completion, navigation and refactoring work on its code. Generated classes appear after a build.

Files in `src/main/permuplate` need that folder marked as a source root. The editor then checks them as Java. Some templates are only complete once generated, so it may show errors in them that the Maven build does not.

**What a plain IDE cannot do** is look inside annotation strings. After renaming a class or a field, search for its old name in `@Permute…` strings and change it by hand. If you forget, the build fails.

## IntelliJ IDEA

Turn on **Settings → Build Tools → Maven → Runner → Delegate IDE build/run actions to Maven**. IntelliJ's internal compiler does not provide an API the processor needs.

The repository also contains a Permuplate plugin for IntelliJ 2023.2 and later. It adds:

- renaming that updates annotation strings as well
- navigation between a template and its generated classes, and a warning when you edit or rename a generated file
- checks for strings that match nothing, methods that will be left out, and bad `@PermuteAnnotation` or `@PermuteThrows` values
- colouring, completion and error marking inside `${…}`

It is not on the JetBrains Marketplace. Build it from source, after running `mvn install` at the top of the repository. It needs Java 17:

```bash
./gradlew buildPlugin
```

Run that in `permuplate-intellij-plugin`. Then choose **Settings → Plugins → ⚙ → Install Plugin from Disk** and pick the zip in `build/distributions`.

## Other editors

There is no plugin for VS Code or Eclipse.
