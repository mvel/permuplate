---
title: Maven plugin configuration
section: reference
order: 3
description: The generate goal, its folders, and what nested generation does.
---

For a first setup, see [Set up your build](../start/setup.md#maven-plugin).

## The `generate` goal

`permuplate-maven-plugin` has one goal, `generate`. It runs in the `generate-sources` phase, before compilation.

| Setting | Default | Meaning |
|---|---|---|
| `templateDirectory` | `src/main/permuplate` | Templates that are read but never compiled themselves. Nested (`inline = true`) templates must be here. |
| `sourceDirectory` | `src/main/java` | Also searched for templates, which must not be `inline`. These *are* compiled. |
| `outputDirectory` | `target/generated-sources/permuplate` | Where results are written. Added to the compile path. |

```xml
<configuration>
  <templateDirectory>${project.basedir}/src/main/templates</templateDirectory>
</configuration>
```

## `inline` and `keepTemplate`

| | `inline = false` (default) | `inline = true` |
|---|---|---|
| Result | one file for each class | nested classes in a copy of the outer class |
| The template must be | a top-level type, or a nested one that becomes top-level | normally a nested static type |
| Records | only with the annotation processor | yes |
| Several templates in one file | separate results | all added to the same outer class, in order |

`keepTemplate = true` also writes the template itself, without its Permuplate annotations. Set it when other code uses the template class. It matters for templates in `src/main/permuplate`, which otherwise leave nothing behind.

## Order of templates in one file

Nested templates run from top to bottom, and those with `@PermuteSource` run last. If one template returns classes made by another in the same file, put the one being returned first.
