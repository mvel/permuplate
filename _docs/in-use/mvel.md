---
title: Permuplate in MVEL
section: in-use
order: 1
description: How MVEL3 generates its tuples, functional interfaces and OOPath builders, with numbers from its source.
---

Permuplate is part of the [MVEL organisation](https://github.com/mvel), next to the expression language itself. MVEL is where it is put to work: MVEL3 runs the Permuplate Maven plugin as part of its normal build.

Permuplate does not depend on MVEL, and nothing in it is specific to MVEL. If your library has families of its own, the same templates work for you.

## What MVEL3 needed

[MVEL3](https://github.com/mvel/mvel) is a statically typed rewrite of MVEL. Expressions are turned into Java and compiled, so MVEL3 needs real Java types to hold and pass typed values: tuples, functions and predicates with more than the two arguments the JDK offers.

It also has *OOPath*, a way to walk through nested objects with a filter at each step. Every step reaches a new type, and a typed API has to remember all of them.

Written by hand, each of those is a family of eight nearly identical classes.

## What is generated

Five templates in [`mvel3-core/src/main/permuplate`](https://github.com/mvel/mvel/tree/main/mvel3-core/src/main/permuplate) produce 47 types:

| Template | Generates | Used for |
|---|---|---|
| `BaseTuple` | `Tuple1` to `Tuple8` | typed groups of values, each tuple extending the one before |
| `FunctionTemplate` | `Function1` to `Function8` | traversal and evaluation, with `andThen` |
| `PredicateConsumerTemplate` | `Predicate1` to `Predicate8` and `Consumer1` to `Consumer8` | filters and actions, with `and`, `or`, `negate`, `andThen` |
| `PathBuilder` | `PathBuilder1` to `PathBuilder8` | the typed OOPath builder |
| `TypedPath` | `TypedPath2` to `TypedPath8` | a reusable OOPath with a known result |

The templates are 586 lines, and the generated code is 2,274. We measured this by running the plugin on MVEL3's `main` branch in December 2026.

## One template, two families

`Predicate3` and `Consumer3` differ in a method name and a return type. MVEL3 uses one template for both, with a second loop over the two names. Shortened, it is:

<!-- sample:apt mvel-pc -->
```java
@Permute(varName = "i", from = "1", to = "8", className = "${F}${i}",
         extraVars = @PermuteVar(varName = "F", values = {"Consumer", "Predicate"}),
         macros = {"method=${F == 'Consumer' ? 'accept' : 'test'}",
                   "ret=${F == 'Consumer' ? 'void' : 'boolean'}"})
@PermuteAnnotation("@FunctionalInterface")
public interface PredicateConsumerTemplate<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    @PermuteDeclr(type = "${ret}", name = "${method}")
    void accept(@PermuteParam(varName = "k", from = "1", to = "${i}",
                              type = "${alpha(k)}", name = "${lower(k)}") A a);
}
```

<!-- generated mvel-pc Predicate3 -->
```java
@FunctionalInterface
public interface Predicate3<A, B, C> {

    boolean test(A a, B b, C c);
}
```

The [real template](https://github.com/mvel/mvel/blob/main/mvel3-core/src/main/permuplate/org/mvel3/units/PredicateConsumerTemplate.java) also has the combinators, and drops the ones that do not apply with `@PermuteOmit(when = "F == 'Consumer'")`.

## Tuples that extend each other

`Tuple3` extends `Tuple2`, which extends `Tuple1`. As a path is walked, values are added one at a time, and code that needs only the first two can still take a longer tuple. The same technique is in [Build tuples](../how-to/tuples.md#as-a-class-chain).

## OOPath: a builder that remembers each step

This is Java, using the generated builders. It is a test in MVEL3:

```java
List<Doctor> results = OOPath.<Hospital>query()
        .path(Hospital::departments)
        .path(Department::teams)
        .path(Team::members)
        .<Doctor>select()
        .where(d -> d.salary() > 130000)
        .toList(sampleHospital());
```

Each `path` returns the next `PathBuilder`, which knows one more type. That is why `Department::teams` is accepted after `Hospital::departments`, and would not be before it. `PathBuilder8` has no `path` method, because there is no `PathBuilder9`.

[Build a fluent builder](../how-to/builders.md) shows how to make one.

## What this shows, and what it does not

It shows Permuplate working in a real build, for ordinary classes, chained classes, interfaces and builders. MVEL3 is itself an alpha, so this is not yet evidence of long use in production.

Next: [Permuplate and Drools](drools.md).
