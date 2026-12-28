---
title: Status and limits
section: reference
order: 5
description: What state the project is in, what it does not do, and when not to use it.
---

## Status

Permuplate is an **alpha**. Annotations may still change between versions.

<!-- unreleased -->
- It is not on Maven Central yet. See [Set up your build](../start/setup.md#get-the-artifacts).
<!-- /unreleased -->
<!-- released
- The latest release on Maven Central is `PERMUPLATE_VERSION`.
-->
- It is built and tested on Java 21, and the generated code targets the Java version you compile for, 17 or later.
- Maven is the only build tool we support.
- It is used in the build of [MVEL3](../in-use/mvel.md), also an alpha.

## Limits

- Ranges are fixed when you build. There is no unlimited arity: you choose the largest one, and callers cannot go past it.
- `alpha` and `lower` stop at 26.
- Annotation text must be a single string literal, and expressions in it are checked only by building.
- Text in `@PermuteBody` is not checked until the generated class is compiled.
- Related families, such as a function and its partially applied form, need `@PermuteReturn` and `@PermuteBody` by hand. See [issue 143](https://github.com/mvel/permuplate/issues/143).

## When not to use it

- **You need two or three sizes and they will not change.** Write them. A template has a cost to read.
- **The arguments all have the same type.** Use varargs or a `List`.
- **The types do not matter to callers.** `Object[]` or a `Map` is simpler.
- **The versions differ in logic, not only in number.** A template full of conditions is harder to follow than the classes it replaces.

It is worth it when the family is wide, the types matter, and the same change would otherwise be made in every copy.

## Compared with other ways

| | Kept in step by | Template is checked as Java |
|---|---|---|
| Copy and paste | you | not a template |
| Your own generator program | running it, and usually committing the result | no |
| A text template engine | the build | no |
| Permuplate | the build | yes with the annotation processor, except text in annotations |

Writing your own generator is a well-tried way: [Vavr](https://github.com/vavr-io/vavr) produces its function and tuple families with one written in Scala. It gives you complete freedom, at the cost of code that builds Java out of strings.
