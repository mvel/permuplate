---
layout: post
title: "What the Tests Found"
date: 2026-04-27
type: phase-update
entry_type: note
subtype: diary
projects: [permuplate]
phase: 2
phase_label: "Phase 2 — The Drools DSL Sandbox"
---

The session started with test coverage and ended with two things that shouldn't
have worked the way they did.

## The 2-Source Filter That Silently Died

Vol2 shipped ctx-optional last session. The tests confirmed the new overloads
compiled and ran for 1-source and 3-source rules. What nobody had checked was
2-source all-facts filters — `filter((p, n) -> p.name().equals(n))` after a join.

Writing the test revealed the bug. Claude and I traced it to `wireHead()` in
`UnitInstance`: the 2-source path calls `subscribeWithFilter()` for both filter
slots, and that method blindly casts every filter to `Predicate2<Context<CTX>, Object>`.
A single-fact filter is stored as a `Predicate2` and survives the cast. An all-facts
filter is stored as a `Predicate3` — ClassCastException at runtime, no warning at
compile time.

The fix routes by arity. A new helper, `isMultiFactFilter()`, checks the predicate's
method parameter count by reflection. Anything with more than 2 params gets wrapped
into the join consumer at the point where both facts are in scope, rather than applied
per-inlet where only one is visible. The 3-source path already did this correctly
through `evaluateAllCombinations`; the 2-source path just needed the same principle.

```java
if (filter1 != null && isMultiFactFilter(filter1)) {
    final Object postJoinFilter = filter1;
    finalConsumer = (c, left, right) -> {
        if (invokePredicate(postJoinFilter, c, new Object[]{left, right}))
            scopedConsumer.accept(c, left, right);
    };
    inletFilter1 = null;
}
```

The chained case — single-fact filter before the join and all-facts after — worked
correctly after the fix. Two more tests to confirm the edge cases.

## Erasure Blocks the Obvious Sandbox Approach

The sandbox still uses ctx-first consumers and predicates everywhere. The plan was
to add no-ctx overloads alongside the existing ones — `fn(a -> ...)` next to
`fn((ctx, a) -> ...)`.

The problem is Java erasure. `Consumer2<DS, A>` and `Consumer2<A, DS>` both erase
to `Consumer2`. You cannot overload them in the same class. Every attempt to add
`fn(Consumer2<A, DS>)` alongside `fn(Consumer2<DS, A>)` fails at compile time.

The solution was to step sideways: generate an entirely new family of interfaces
with distinct class names. `NCtxConsumer1<A>`, `NCtxConsumer2<A, B>`,
`NCtxPredicate1<A>`, and so on — no context parameter, different class, different
erasure. Both overloads coexist without conflict because Java's overload resolution
is based on class identity after erasure, not type argument layout.

```java
// Both live on the same class without conflict:
public RuleResult<DS> fn(Consumer2<DS, A> action) { ... }    // ctx-first
public RuleResult<DS> fn(NCtxConsumer1<A> action) { ... }    // no-ctx
```

A second Permuplate template, `FunctionalTemplate2`, generates the new family the
same way `FunctionalTemplate1` generates `Consumer2..7` and `Predicate2..7`. One
template, twelve interfaces, zero runtime overhead.

There's one wrinkle. At arity 2, the no-ctx all-facts overload (`NCtxPredicate2<A, B>`)
and the ctx-first single-fact overload (`Predicate2<DS, B>`) both expose a 2-param
functional interface. Java can't distinguish a 2-param lambda targeting `(A a, B b)`
from one targeting `(DS ctx, B b)` — the lambda is ambiguous. The no-ctx all-facts
overload is suppressed at arity 2; users who need no-ctx at that arity use the
single-fact form instead.

Nine new tests in vol2, five in the sandbox.
