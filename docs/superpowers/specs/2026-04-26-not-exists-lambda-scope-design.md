# Design: not/exists Lambda Scope with Outer Fact Access

**Date:** 2026-04-26
**Status:** Approved

---

## Summary

Add a lambda-form overload of `not()` and `exists()` to every `JoinNGate` class in the Drools DSL sandbox. The lambda receives a `JoinNGate` of the outer arity as its scope — same type family, no new classes. Inside the scope, the user chains `join()` and `filter()` exactly as in the outer chain; predicates see all outer + inner facts at full arity.

The existing chain form (`.not().join().filter().end()`) is kept unchanged. This is a purely additive change. `END`, `NotScope`, and `ExistsScope` are not touched.

---

## Motivation

The existing chain form has no access to outer facts inside the scope:

```java
builder.from(Ctx::persons)
    .not()
    .join(Ctx::orders)
    .filter((Object)(Predicate2<Ctx, Order>)(ctx, o) -> o.isPremium()) // can't see Person
    .end()
    .fn((ctx, p) -> ...);
```

The new lambda form gives full outer-fact access and cleaner scoping:

```java
builder.from(Ctx::persons)
    .not(scope -> scope
        .join(Ctx::orders)
        .filter((ctx, p, o) -> o.customerId() == p.id() && o.isPremium()))
    .fn((ctx, p) -> ...);
```

---

## API Design

### New overloads on every JoinNGate (generated, arity 1–6)

```java
// JoinNGate<DS, A, B, ...> gains:
public JoinNGate<DS, A, B, ...> not(Consumer<JoinNGate<DS, A, B, ...>> scopeFn) { ... }
public JoinNGate<DS, A, B, ...> exists(Consumer<JoinNGate<DS, A, B, ...>> scopeFn) { ... }
```

- Parameter type varies with arity via `@PermuteDeclr` on the `scopeFn` parameter; return type via `@PermuteSelf`. Both are real Java — only `newScopeBuilder()` uses `@PermuteBody`.
- Scope builder uses `Void` as `END` — it is discarded when the lambda returns and never calls `end()`.
- Java resolves `not()` vs `not(Consumer<...>)` at the call site by overload resolution.

### Type trace — two outer facts

```java
builder.from(Ctx::persons)                         // Join1First<DS, Person>
    .join(Ctx::accounts)                           // Join2First<DS, Person, Account>
    .filter((ctx, p, a) -> a.ownerId() == p.id())
    .not(scope -> scope                            // scope: Join2Gate<DS, Person, Account>
        .join(Ctx::orders)                         //   → Join3First<DS, Person, Account, Order>
        .filter((ctx, p, a, o) ->
            o.customerId() == p.id()
            && o.amount() > a.balance()))          // lambda returns
                                                   // → Join2Gate<DS, Person, Account>
    .fn((ctx, p, a) -> ...);
```

### Chained scopes

```java
builder.from(Ctx::persons)
    .not(scope -> scope
        .join(Ctx::orders)
        .filter((ctx, p, o) -> o.customerId() == p.id() && o.amount() > 1000))
    .exists(scope -> scope
        .join(Ctx::accounts)
        .filter((ctx, p, a) -> a.ownerId() == p.id() && a.balance() > 500))
    .fn((ctx, p) -> ...);
```

---

## Implementation

### 1. `JoinBuilder.java` template — new scope methods

Add three methods to `Join0Gate`. `not()` and `exists()` are valid, compilable Java with real typed bodies. The only `@PermuteBody` is on `newScopeBuilder()`, which exists solely because Java has no syntax for "construct an instance of my own generated class name" — the irreducible minimum of string-template surface.

```java
// Real Java — type-checked in the template, no @PermuteBody needed
@PermuteSelf
public Join0Gate<Void, DS, A> not(
    @PermuteDeclr(type = "java.util.function.Consumer<Join${i}Gate<Void, DS, ${alphaList}>>")
    Consumer<Join0Gate<Void, DS, A>> scopeFn) {
    RuleDefinition<DS> scopeRd = new RuleDefinition<>("not-scope");
    rd.addNot(scopeRd);
    for (int k = 0; k < rd.factArity(); k++) scopeRd.addOuterPlaceholder();
    scopeFn.accept(newScopeBuilder(scopeRd));
    return cast(this);
}

@PermuteSelf
public Join0Gate<Void, DS, A> exists(
    @PermuteDeclr(type = "java.util.function.Consumer<Join${i}Gate<Void, DS, ${alphaList}>>")
    Consumer<Join0Gate<Void, DS, A>> scopeFn) {
    RuleDefinition<DS> scopeRd = new RuleDefinition<>("exists-scope");
    rd.addExists(scopeRd);
    for (int k = 0; k < rd.factArity(); k++) scopeRd.addOuterPlaceholder();
    scopeFn.accept(newScopeBuilder(scopeRd));
    return cast(this);
}

// @PermuteBody confined to the one thing real Java can't express:
// constructing an instance of the current generated class by name.
@PermuteSelf
@PermuteBody(body = "{ return new Join${i}Gate<>(null, scopeRd); }")
protected Join0Gate<Void, DS, A> newScopeBuilder(RuleDefinition<DS> scopeRd) {
    return new Join0Gate<>(null, scopeRd); // template placeholder
}
```

Note: `Void` as END for the scope builder is intentional — the scope is a temporary builder discarded when the lambda returns; it never calls `end()`.

Java resolves `not()` vs `not(Consumer<...>)` at the call site by overload resolution.

### 2. `RuleDefinition.java` — outer-fact placeholder support

Two additions:

- `addOuterPlaceholder()` — registers a fact position as "outer" (no DataSource; value is injected at runtime). Increments `accumulatedFacts`.
- `outerArity()` — returns the number of placeholder positions.

### 3. Runtime evaluation — per-outer-tuple for lambda form

`RuleDefinition.executePipeline()` currently evaluates not/exists globally. Add an overload used by the outer pipeline when processing not/exists sub-networks that have outer placeholders:

```java
// called for each outer tuple:
boolean scopeMatches(RuleDefinition<DS> scopeRd, Object[] outerFacts, DS ds)
```

Steps:
1. Inject `outerFacts[k]` into placeholder position `k` in the scope RD.
2. Execute the scope's inner sources (DataSource-backed positions only).
3. Evaluate scope filters at full arity (outer + inner facts combined).
4. Return whether any tuple matches.

The outer `executePipeline()` uses `scopeMatches()` when `scopeRd.outerArity() > 0`, and the existing global path when `outerArity() == 0` (chain form, unchanged behaviour).

### 4. No changes to

- `BaseRuleBuilder<END>` — kept as-is
- `NotScope<OUTER, DS>` / `ExistsScope<OUTER, DS>` — kept as-is
- Existing chain form (`not()`, `exists()`) — kept as-is
- Existing tests — kept as-is (new tests added alongside)

---

## Testing

New test methods in `RuleBuilderTest`:

| Test | Verifies |
|---|---|
| `testLambdaNotScopeReferencesOuterFact` | filter inside `not` references the outer Person; only persons with no matching order pass |
| `testLambdaExistsScopeReferencesOuterFact` | filter inside `exists` references outer Person; only persons with a matching order pass |
| `testLambdaNotTwoOuterFacts` | scope filter references both outer Person and Account |
| `testChainedLambdaNotThenExists` | `.not(scope->...).exists(scope->...)` both referencing outer fact |
| `testLambdaAndChainFormCoexist` | both overloads callable on the same chain without ambiguity |

Runtime path for chain form (global evaluation) must remain unchanged — existing tests cover this.

---

## Files Changed

| File | Change |
|---|---|
| `JoinBuilder.java` | Add `not(Consumer)`, `exists(Consumer)`, `newScopeBuilder()` to `Join0Gate` |
| `RuleDefinition.java` | Add `addOuterPlaceholder()`, `outerArity()`, `scopeMatches()` |
| `RuleBuilderTest.java` | Add 5 new test methods |

Generated output in `target/generated-sources/permuplate/` regenerates automatically on build.
