---
title: Expressions
section: reference
order: 2
description: What may go inside ${…}, the names available there, and the built-in functions.
---

Text inside `${…}` is evaluated with [Apache Commons JEXL 3](https://commons.apache.org/proper/commons-jexl/). Text outside is copied as it is.

## Where `${…}` is and is not used

| Attribute | Write |
|---|---|
| names, types, bodies, `from`, `to`, `index` | `"${i-1}"`, or a plain number such as `"1"` |
| `@PermuteFilter` value | `"${i} != 4"` |
| `when` on `@PermuteOmit`, `@PermuteReturn` and `@PermuteBody` | a bare expression: `"i > 3"` |
| `when` on `@PermuteAnnotation`, `@PermuteThrows` and `@PermuteSwitchArm` | `"${i > 3}"` |
| `typeArgs` | a bare expression giving text: `"typeArgList(1, i, 'alpha') + ', R'"` |
| `macros` | `"name=expression"`, bare |

Use single quotes for text inside an expression. An expression may not contain `}`.

Each attribute must be a single string literal. Text blocks and strings joined with `+` are not supported.

## Names you can use

| Name | Comes from |
|---|---|
| the `varName` of `@Permute` | a number, or text when `values` is used |
| the `varName` of each `@PermuteVar` | the same |
| the `varName` of an inner annotation | only inside that annotation, or for `@PermuteMethod` the whole method |
| `strings` entries | `"key=value"` on `@Permute` |
| `macros` entries | evaluated for each arity, in order |
| `-Apermuplate.name=value` | compiler arguments; annotation processor only |
| `-Dpermuplate.name=value` | system properties |

If the same name is set more than once, `strings` wins, then `-A`, then `-D`.

A value from `strings`, `-A` or `-D` is a number if it is a plain whole number such as `8` or `-2`. Anything else, `007` and `1.5` included, is text.

## Functions

| Function | Result | Example |
|---|---|---|
| `alpha(n)` | the `n`th capital letter, 1 to 26 | `alpha(3)` → `C` |
| `lower(n)` | the `n`th small letter, 1 to 26 | `lower(3)` → `c` |
| `typeArgList(from, to, style)` | a comma-separated list; empty when `from > to` | see below |
| `capitalize(s)` | first letter in upper case | `capitalize('int')` → `Int` |
| `decapitalize(s)` | first letter in lower case | `decapitalize('Int')` → `int` |
| `max(a, b)` | the larger | `max(2, i)` |
| `min(a, b)` | the smaller | `min(i, 4)` |

The `style` of `typeArgList`:

| Call | Result |
|---|---|
| `typeArgList(1, 3, 'alpha')` | `A, B, C` |
| `typeArgList(1, 3, 'lower')` | `a, b, c` |
| `typeArgList(1, 3, 'T')` | `T1, T2, T3` |
| `typeArgList(2, 4, 'arg')` | `arg2, arg3, arg4` |

Any style other than `alpha` or `lower` is used as a prefix.

A value may have the same name as a function. `max` is then the value and `max(a, b)` is still the function.
