---
title: Build a fluent builder whose type grows
section: how-to
order: 3
description: Each call adds a type parameter, and the last step stops by itself.
---

The aim is a chain where the compiler remembers the type of everything added so far:

<!-- sample:statements args -->
```java
String line = Args.of("Ada").and(36).and(true)
        .into((name, age, active) -> name + " " + age + " " + active);
```

Here `name` is a `String`, `age` an `Integer` and `active` a `Boolean`. Each `and` must return a *different* class with one more type parameter.

## The template

You need one function family to receive the values, and one builder family. Both templates are ordinary interfaces in `src/main/java`.

The function, as in [Build functional interfaces](functional-interfaces.md):

<!-- sample:apt args -->
```java
@Permute(varName = "i", from = "2", to = "5", className = "Fn${i}")
public interface Fn1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A, R> {

    R apply(@PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a);
}
```

The builder. `and` returns a version of itself that remembers one more value:

<!-- sample:apt args -->
```java
@Permute(varName = "i", from = "2", to = "5", className = "Args${i}",
         macros = {"args=typeArgList(1, i, 'lower')", "next=typeArgList(1, i+1, 'alpha')"})
public interface Args1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    <R> R into(@PermuteDeclr(type = "Fn${i}<${typeArgList(1, i, 'alpha')}, R>") Fn1<A, R> fn);

    @PermuteTypeParam(varName = "m", from = "${i+1}", to = "${i+1}", name = "${alpha(m)}")
    @PermuteReturn(className = "Args${i+1}", typeArgs = "next")
    @PermuteBody(body = "{ return new Args${i+1}<>() { public <R> R into(Fn${i+1}<${next}, R> fn) { return Args${i}.this.into((${args}) -> fn.apply(${args}, value)); } }; }")
    default <B> Args2<A, B> and(B value) {
        return new Args2<>() {
            public <R> R into(Fn2<A, B, R> fn) {
                return Args1.this.into(a -> fn.apply(a, value));
            }
        };
    }
}
```

And a hand-written starting point:

<!-- sample:apt args -->
```java
public class Args {
    public static <A> Args1<A> of(A first) {
        return new Args1<>() {
            public <R> R into(Fn1<A, R> fn) {
                return fn.apply(first);
            }
        };
    }
}
```

## What you get

<!-- generated args Args3 -->
```java
public interface Args3<A, B, C> {

    <R> R into(Fn3<A, B, C, R> fn);

    default <D> Args4<A, B, C, D> and(D value) {
        return new Args4<>() {

            public <R> R into(Fn4<A, B, C, D, R> fn) {
                return Args3.this.into((a, b, c) -> fn.apply(a, b, c, value));
            }
        };
    }
}
```

There are no casts, and the compiler checks every step of the generated code.

## How the pieces work

**The next type parameter.** `@PermuteTypeParam` on a *method* renames that method's own type parameter. With `from` and `to` both `${i+1}`, the single letter becomes the next one: `B`, then `C`, then `D`. The parameter `B value` follows.

**The next class.** `@PermuteReturn` names the class one step up, with one more type argument.

**The last step.** `Args5.and()` would have to return an `Args6`, which does not exist. Permuplate sees that `Args6` is outside the family and leaves `and()` out of `Args5`. Calling it is a compile error, not a run-time surprise.

**The body.** It names two arities and uses an untyped lambda, so it is given as text with `@PermuteBody`. That text must be one string on one line, so `macros` keeps it short: `args` is `a, b, c` and `next` is `A, B, C, D`. The real method body next to it is what `Args1` itself uses.

## If a method disappears

The rule that removes the last `and()` applies to every `@PermuteReturn`. If a method you expected is missing, its `className` probably points outside the family. Set `alwaysEmit = true` when that is intended, for instance when `build()` returns a class of your own.

The same technique carries the Drools rule builder in this repository, where each `join()` adds a fact type. See [Permuplate and Drools](../in-use/drools.md).
