---
title: Core concepts
section: start
order: 2
description: Templates, loops, placeholders and call expansion. Enough to read any Permuplate template.
---

## Arity, and why Java makes you repeat it

*Arity* is how many inputs something takes. Java has no way to say "a function of any number of typed arguments". An interface taking three typed arguments is a different type from one taking four, so each needs its own declaration. That is why libraries contain `Tuple1` to `Tuple8`, or `Function3` to `Function9`.

Permuplate generates such a family from one member of it.

## The template

A template is a class, interface, record or enum with `@Permute` on it:

```java
@Permute(varName = "i", from = "2", to = "5", className = "Predicate${i}")
```

- `varName`, `from` and `to` make a loop. Both ends are included.
- `className` names each result. Its fixed text (`Predicate`) must appear in the template's own name. That catches typing mistakes.

The template itself is not one of the results, so its name must differ from all of them. The usual habit is to write the smallest member by hand as the template (`Predicate1`) and generate the rest from 2.

You can loop over words instead of numbers with `values`. See [Generate by name instead of number](../how-to/names.md).

## Placeholders

Inside a template you write the *smallest* version of each thing that grows, and annotate it. Permuplate calls this a **sentinel**: one parameter standing for many.

| You write | You annotate it with | It becomes, at `i = 3` |
|---|---|---|
| type parameter `<A>` | `@PermuteTypeParam` | `<A, B, C>` |
| parameter `A a` | `@PermuteParam` | `A a, B b, C c` |
| field `Callable1 c1` | `@PermuteDeclr` | `Callable3 c3` |
| return type | `@PermuteReturn` | `Step4<A, B, C, D>` |

`@PermuteTypeParam` and `@PermuteParam` have loops of their own, inside the main one. In `to = "${i}"` the inner loop runs up to the outer value.

## Calls expand by themselves

When a parameter is expanded, every call in the method body that passes it on is expanded too. `test(a)` becomes `test(a, b, c)`. In the same way, renaming a field with `@PermuteDeclr` renames its uses.

This only applies to arguments of a call. An expression such as `a.hashCode()` is not a call that passes `a` on, so it is left alone. For those cases, write the body yourself: see [Change the body](../how-to/bodies.md).

## Expressions

Most annotation strings can contain `${…}`. Inside is a small expression language, [JEXL](https://commons.apache.org/proper/commons-jexl/): arithmetic such as `${i-1}`, comparisons, and a few built-in functions.

| Expression | At `i = 3` |
|---|---|
| `${i+1}` | `4` |
| `${alpha(i)}` | `C` |
| `${lower(i)}` | `c` |
| `${typeArgList(1, i, 'alpha')}` | `A, B, C` |

The full list is in [Expressions](../reference/expressions.md).

## Members that should not exist

At the end of a family, some methods make no sense. If `Step3.and()` returns a `Step4`, and there is no `Step4`, then `Step3` must not have `and()`.

Permuplate handles this itself: a method whose `@PermuteReturn` names a class outside the generated family is left out. This is called **boundary omission**. You can also leave things out on purpose. See [Leave out a class or a method](../how-to/leave-out.md).

## Two ways to run it

| | Annotation processor | Maven plugin |
|---|---|---|
| Templates live in | `src/main/java` | `src/main/permuplate` |
| Is the template compiled as Java? | Yes | No, it is only read |
| Results | separate classes | separate or nested classes |
| Features | most | all |

Start with the annotation processor. Move to the plugin when you need nested classes or a [plugin-only feature](../reference/annotations.md#which-mode). [Set up your build](setup.md) covers both.

## What is checked, and when

With the annotation processor, your template is real Java. The compiler checks it, your IDE understands it, and then the generated classes are compiled as well.

Two things are less protected:

- **Annotation strings.** `type = "Callable${i}"` is text. If you rename `Callable1`, the IDE will not change it unless you use the [IntelliJ plugin](../reference/ide.md).
- **Plugin templates.** Files in `src/main/permuplate` are never compiled themselves. A mistake there shows up when the *generated* class is compiled, and the error points at the generated file.

In both cases a mistake stops the build. It does not reach run time.
