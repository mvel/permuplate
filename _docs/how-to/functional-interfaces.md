---
title: Build functional interfaces
section: how-to
order: 1
description: Function3, Predicate5 and the like, with combinators, and families that grow in two directions.
---

[Getting started](../start/getting-started.md) builds a plain `Predicate` family. This page adds a return type, combinator methods, and a second direction of growth.

## Keep a type parameter that does not grow

A function has argument types that grow and one result type that does not. Annotate only the one that grows:

<!-- sample:apt fn -->
```java
@Permute(varName = "i", from = "2", to = "6", className = "Fn${i}",
         macros = "args=typeArgList(1, i, 'lower')")
@PermuteAnnotation("@FunctionalInterface")
public interface Fn1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A, R> {

    R apply(@PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a);

    @PermuteReturn(className = "Fn${i}", typeArgs = "typeArgList(1, i, 'alpha') + ', V'")
    @PermuteBody(body = "{ return (${args}) -> after.apply(apply(${args})); }")
    default <V> Fn1<A, V> andThen(java.util.function.Function<? super R, ? extends V> after) {
        return (a) -> after.apply(apply(a));
    }
}
```

At `i = 3`:

<!-- generated fn Fn3 -->
```java
@FunctionalInterface
public interface Fn3<A, B, C, R> {

    R apply(A a, B b, C c);

    default <V> Fn3<A, B, C, V> andThen(java.util.function.Function<? super R, ? extends V> after) {
        return (a, b, c) -> after.apply(apply(a, b, c));
    }
}
```

`andThen` needs help in two places:

- **The return type** changes with the arity, so `@PermuteReturn` spells it out.
- **The body** contains a lambda, and lambda parameters without types are not expanded. `@PermuteBody` replaces the body with generated text.

`macros` gives the argument list `a, b, c` a short name, because the body needs it twice.

Letters skip nothing: `alpha` runs from `A` to `Z`. If your fixed type parameter is `R`, an 18-argument version would collide with it. Pick a longer name, or `T1, T2, …`, for families that large.

## Return a lambda without writing the body as text

If the lambda parameters have types, you can annotate them directly and keep the body as real Java:

<!-- sample:apt typed-lambda -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Check${i}")
public interface Check1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    boolean test(@PermuteParam(varName = "k", from = "1", to = "${i}",
                               type = "${alpha(k)}", name = "${lower(k)}") A a);

    @PermuteReturn(className = "Check${i}", typeArgs = "typeArgList(1, i, 'alpha')")
    default Check1<A> negate() {
        return (@PermuteParam(varName = "k", from = "1", to = "${i}",
                              type = "${alpha(k)}", name = "${lower(k)}") A a) -> !test(a);
    }
}
```

<!-- generated typed-lambda Check3 -->
```java
    default Check3<A, B, C> negate() {
        return (A a, B b, C c) -> !test(a, b, c);
    }
```

## Grow in two directions

Sometimes two things vary independently: how many inputs arrive from the left, and how many from the right. `extraVars` adds a second loop, and Permuplate generates every combination:

<!-- sample:apt cross -->
```java
@Permute(varName = "l", from = "1", to = "3", className = "JoinTest${l}x${r}",
         extraVars = @PermuteVar(varName = "r", from = "1", to = "2"))
public interface JoinTest0x0<
        @PermuteTypeParam(varName = "k", from = "1", to = "${l}", name = "L${k}") L1,
        @PermuteTypeParam(varName = "k", from = "1", to = "${r}", name = "R${k}") R1> {

    boolean matches(
            @PermuteParam(varName = "k", from = "1", to = "${l}", type = "L${k}", name = "left${k}") L1 left1,
            @PermuteParam(varName = "k", from = "1", to = "${r}", type = "R${k}", name = "right${k}") R1 right1);
}
```

This makes six interfaces, `JoinTest1x1` to `JoinTest3x2`. One of them:

<!-- generated cross JoinTest3x2 -->
```java
public interface JoinTest3x2<L1, L2, L3, R1, R2> {

    boolean matches(L1 left1, L2 left2, L3 left3, R1 right1, R2 right2);
}
```

To drop combinations you do not want, see [Leave out a class or a method](leave-out.md).
