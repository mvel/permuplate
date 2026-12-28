---
title: Fix a problem
section: how-to
order: 10
description: Common errors and surprises, what causes them, and what to change.
---

First look at what was generated. It is ordinary Java, and usually makes the problem obvious:

- annotation processor: `target/generated-sources/annotations`
- Maven plugin: `target/generated-sources/permuplate`

## Nothing was generated

- **Annotation processor:** check that `permuplate-processor` is in `annotationProcessorPaths` and that `-proc:none` is not set.
- **Maven plugin:** check that the plugin has an `<execution>` with the `generate` goal, and that the template is in `src/main/permuplate`.

## Cannot find symbol: the generated class

If the message is about a class you expected to be generated, look for an *earlier* error from Permuplate. When a template is rejected, everything that uses its results fails too.

In IntelliJ, if Maven succeeds and the editor does not, turn on **Settings → Build Tools → Maven → Runner → Delegate IDE build/run actions to Maven**. IntelliJ's own compiler does not provide an API the processor needs.

## Duplicate class

Either the processor and the plugin are both active in the module, or the template has the same name as one of its results. Use one tool, and name the template outside the range: `Tuple1` when generating from 2.

## A method is missing

- Its `@PermuteReturn` names a class outside the family, so it was left out. Set `alwaysEmit = true` if you want it anyway. See [Often you need neither](leave-out.md#often-you-need-neither).
- Or the range of its `@PermuteMethod` is empty at that arity.

## The body still uses the first parameter only

Only arguments of calls are expanded. `f(a)` becomes `f(a, b, c)`, but `a + 1`, `a.name()` and an untyped lambda `(a) -> …` stay as they are. Give the lambda parameter a type and annotate it, or [write the body as text](bodies.md#replace-the-whole-body).

## Error messages

| Message | What to do |
|---|---|
| `className "…" contains no variables — every permutation will…` | Put the loop variable in `className`. |
| `className "…" has a literal that does not appear as a substring of the template class name` | The fixed part of `className` must occur in the template's name. Check for a typing mistake, or rename the template. |
| `className "…" never uses extraVars variable "…"` | Two loops would produce the same name twice. Use both variables. |
| `@PermuteDeclr type literal does not match any substring of…` | The fixed part of `type` must occur in the type you declared. Declare a member of the same family, such as `Callable1` for `Callable${i}`. |
| `name string "" has no static literal` | `@PermuteDeclr` on a constructor parameter needs a `name`. |
| `invalid range: from=… is greater than to=…` | Nothing would be generated. Check the two ends. |
| `from/to expression failed to evaluate: … is undefined` | A name in the range is not set. See [Set the range from outside](configure.md#set-the-range-from-outside). |
| `Expression did not evaluate to a number` | The value is not a whole number. Check what `strings`, `-D` or `-A` gives the name. |
| `@PermuteFilter eliminates all permutations in the range` | No value passes the filter. |
| `inline = true requires permuplate-maven-plugin` | Nested results need the [Maven plugin](../start/setup.md#maven-plugin). |
| `@PermuteSource requires the Maven plugin` | As above. |
| `@PermuteSwitchArm generates Java 21 pattern matching syntax` | Set `<release>21</release>`, or use `@PermuteCase`. |
| `alpha(n): n must be between 1 and 26` | There are only 26 letters. Use names such as `T${k}`. |
| `… is not StringLiteralExpr, it is TextBlockLiteralExpr` (or `BinaryExpr`) | Annotation text must be one plain string. Text blocks and strings joined with `+` are not supported. |

## An annotation seems to be ignored

Several annotations work only with the Maven plugin, and the annotation processor says nothing about some of them. Check the [table of modes](../reference/annotations.md#which-mode).

## Still stuck?

Open an [issue](https://github.com/mvel/permuplate/issues) with the template and the class you expected.
