---
title: Configure ranges and shorten templates
section: how-to
order: 9
description: Give names to long expressions, and set the largest arity from the build.
---

## Set the range from outside

This works with the **annotation processor** only. Use a name in the range, and multiply it by one:

```java
@Permute(varName = "i", from = "2", to = "${maxArity * 1}", className = "Tuple${i}")
```

Then set it on the command line:

```bash
mvn compile -Dpermuplate.maxArity=8
```

Or fix it in the `pom.xml` with a compiler argument:

```xml
<compilerArgs>
  <arg>-Apermuplate.maxArity=8</arg>
</compilerArgs>
```

The part after `permuplate.` is the name to use. If both are given, `-A` wins. If neither is, the build fails with an error on the annotation.

Two details matter in the current alpha:

- **Why `* 1`?** Values from outside arrive as text, and a range must be a number. The arithmetic converts it.
- **Do not use the name `max`.** That is a [built-in function](../reference/expressions.md#functions), and the built-in one wins.

With the Maven plugin, `-Dpermuplate.*` values do not reach the range yet. Write the limit in the annotation.

## Fixed names

`strings` holds constants for one template. They are available in every expression and win over values from outside:

<!-- sample:apt strings -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "${prefix}Tuple${i}",
         strings = "prefix=My")
public record MyTuple1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "T${k}") T1>(
        @PermuteParam(varName = "k", from = "1", to = "${i}", type = "T${k}", name = "t${k}") T1 t1) {
}
```

## Name a long expression

`macros` holds expressions that are worked out again for each arity. Later ones may use earlier ones:

<!-- sample:apt macros -->
```java
@Permute(varName = "i", from = "2", to = "5", className = "Fun${i}",
         macros = {"types=typeArgList(1, i, 'alpha')", "args=typeArgList(1, i, 'lower')"})
public interface Fun1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A, R> {

    R apply(@PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a);

    @PermuteReturn(className = "Fun${i}", typeArgs = "types + ', V'")
    @PermuteBody(body = "{ return (${args}) -> after.apply(apply(${args})); }")
    default <V> Fun1<A, V> andThen(Fun1<R, V> after) {
        return (a) -> after.apply(apply(a));
    }
}
```

A macro must not share its name with a [built-in function](../reference/expressions.md#functions), because the built-in one wins without a warning. A macro that cannot be evaluated is skipped, and the error appears where it is used.

With the Maven plugin you can also share macros between nested templates with [`@PermuteMacros`](../reference/annotations.md#permutemacros), pieces of body text with [`@PermuteBodyFragment`](../reference/annotations.md#permutebodyfragment), and whole methods with [`@PermuteMixin`](../reference/annotations.md#permutemixin).
