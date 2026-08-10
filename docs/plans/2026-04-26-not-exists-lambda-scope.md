# not/exists Lambda Scope Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add lambda-form `not(Consumer<JoinNGate>)` and `exists(Consumer<JoinNGate>)` overloads to every `JoinNGate` class, giving scope filters typed access to outer facts via per-outer-tuple evaluation.

**Architecture:** `RuleDefinition` gains mutable outer-fact placeholders injected before each scope evaluation; `matchedTuplesFrom` routes not/exists to per-tuple or global evaluation based on `outerArity()`; `JoinBuilder.java` template gains three new methods (`not`, `exists`, `newScopeBuilder`) that are real Java bodies — only `newScopeBuilder` uses `@PermuteBody` for the self-referential class construction.

**Tech Stack:** Java 17, Permuplate Maven plugin, JUnit 4 + AssertJ (existing test infrastructure), GitHub issue #123.

**Issue:** All commits must reference `#123`. The feature belongs to epic: Drools DSL sandbox improvements.

---

## Test Fixture Reference

Tests in `RuleBuilderTest` use this setup (from `@Before`):

```java
ctx = new Ctx(
    DataSource.of(new Person("Alice", 30), new Person("Bob", 17)),
    DataSource.of(new Account("ACC1", 1000.0), new Account("ACC2", 50.0)),
    DataSource.of(new Order("ORD1", 150.0), new Order("ORD2", 25.0)),
    ...
);
```

Domain: `Person(name, age)`, `Account(id, balance)`, `Order(id, amount)`.

---

## File Map

| File | Change |
|---|---|
| `permuplate-mvn-examples/src/main/permuplate/.../RuleDefinition.java` | Add `OuterPlaceholder` inner class, `outerPlaceholders` list, `addOuterPlaceholder()`, `outerArity()`, `scopeMatches()`; update `matchedTuplesFrom()` not/exists filters |
| `permuplate-mvn-examples/src/main/permuplate/.../JoinBuilder.java` | Add `not(Consumer)`, `exists(Consumer)`, `newScopeBuilder()` to `Join0Gate` |
| `permuplate-mvn-examples/src/test/java/.../RuleBuilderTest.java` | Add 5 new test methods in a new `// Lambda not()/exists() scopes` section |
| `permuplate-mvn-examples/DROOLS-DSL.md` | Update features table, scope description, add lambda-form examples, remove "sandbox simplification" note for the new form |
| `ARCHITECTURE.md` | No changes needed — covers processor internals, not the DSL sandbox |
| `DECISIONS.md` | Add entry: per-outer-tuple evaluation via mutable `OuterPlaceholder` cells |
| `permuplate-mvn-examples/src/main/permuplate/.../JoinBuilder.java` | Update Javadoc on scope methods to describe both forms |

Paths abbreviated — full paths below in each task.

---

## Task 1: RuleDefinition — outer placeholder infrastructure (TDD)

**Files:**
- Modify: `permuplate-mvn-examples/src/main/permuplate/io/quarkiverse/permuplate/example/drools/RuleDefinition.java`
- Test: `permuplate-mvn-examples/src/test/java/io/quarkiverse/permuplate/example/drools/RuleBuilderTest.java`

- [ ] **Step 1: Write failing tests for `addOuterPlaceholder()` and `outerArity()`**

Add this section to `RuleBuilderTest.java` after the existing `// not() and exists() scopes` block:

```java
// =========================================================================
// Lambda not()/exists() scopes — per-outer-tuple evaluation
// =========================================================================

@Test
public void testLambdaNotScopeReferencesOuterFact() {
    // not(scope) references the outer Person by name.
    // Alice: scope finds ACC1 (name matches "Alice" && balance > 500) → scope matches → Alice BLOCKED
    // Bob:   scope finds nothing (name "Bob" never matches "Alice") → scope empty → Bob PASSES
    var rule = builder.from(Ctx::persons)
            .not(scope -> scope
                    .join(Ctx::accounts)
                    .filter((ctx, p, a) -> p.name().equals("Alice") && a.balance() > 500.0))
            .fn((ctx, p) -> {});

    rule.run(ctx);
    assertThat(rule.executionCount()).isEqualTo(1);
    assertThat(((Person) rule.capturedFact(0, 0)).name()).isEqualTo("Bob");
}

@Test
public void testLambdaExistsScopeReferencesOuterFact() {
    // exists(scope) references the outer Person by age.
    // Alice (30): scope finds ACC1 where p.age() > 20 && balance > 500 → scope matches → Alice PASSES
    // Bob (17):   scope finds nothing (17 not > 20) → scope empty → Bob BLOCKED
    var rule = builder.from(Ctx::persons)
            .exists(scope -> scope
                    .join(Ctx::accounts)
                    .filter((ctx, p, a) -> p.age() > 20 && a.balance() > 500.0))
            .fn((ctx, p) -> {});

    rule.run(ctx);
    assertThat(rule.executionCount()).isEqualTo(1);
    assertThat(((Person) rule.capturedFact(0, 0)).name()).isEqualTo("Alice");
}

@Test
public void testLambdaNotTwoOuterFacts() {
    // Outer chain: persons × accounts. Scope references BOTH outer facts.
    // Filter: "no order where amount > person.age AND amount < account.balance"
    // Alice(30)+ACC1(1000): ORD1(150) → 150>30 AND 150<1000 → scope matches → BLOCKED
    // Alice(30)+ACC2(50):   ORD1(150) → 150>30 AND 150<50 false; ORD2(25) → 25>30 false → empty → PASSES
    // Bob(17)+ACC1(1000):   ORD1(150) → 150>17 AND 150<1000 → scope matches → BLOCKED
    // Bob(17)+ACC2(50):     ORD1(150) → 150>17 AND 150<50 false; ORD2(25) → 25>17 AND 25<50 → scope matches → BLOCKED
    // Only (Alice, ACC2) survives.
    var rule = builder.from(Ctx::persons)
            .join(Ctx::accounts)
            .not(scope -> scope
                    .join(Ctx::orders)
                    .filter((ctx, p, a, o) -> o.amount() > p.age() && o.amount() < a.balance()))
            .fn((ctx, p, a) -> {});

    rule.run(ctx);
    assertThat(rule.executionCount()).isEqualTo(1);
    assertThat(((Person) rule.capturedFact(0, 0)).name()).isEqualTo("Alice");
    assertThat(((Account) rule.capturedFact(0, 1)).id()).isEqualTo("ACC2");
}

@Test
public void testChainedLambdaNotThenExists() {
    // not: "no account where balance > person.age * 10"
    //   Alice(30): 300. ACC1=1000>300 → scope matches → Alice BLOCKED by not
    //   Bob(17):   170. ACC1=1000>170 → scope matches → Bob BLOCKED by not
    // No one passes not. Exists never evaluated. Result: 0.
    //
    // Adjust: not "no order where amount > p.age" AND exists "some account where balance > p.age * 20"
    // not: ORD1(150)>Alice(30)? yes → Alice blocked.  ORD1(150)>Bob(17)? yes → Bob blocked.
    //
    // Use reversed: not "no account where balance < p.age" (no account costs less than age):
    //   Alice(30): ACC2=50>30 → false for "<", ACC1=1000 not<30 → scope empty → NOT passes
    //   Bob(17):   ACC2=50>17 → false for "<", ACC1=1000 not<17 → scope empty → NOT passes
    // Both pass not. Then exists "some order where amount > p.age * 5":
    //   Alice(30): ORD1(150)>150? no. Exact: 150 > 30*5=150? no (not strictly greater). Use 4:
    //              ORD1(150)>120 → YES → Alice passes exists
    //   Bob(17):   ORD1(150)>68 → YES → Bob passes exists
    // Both pass. Not discriminating enough.
    //
    // Clearest discriminating chain:
    // not(p.name=="Alice" && balance>500) → Bob only survives
    // exists(p.age > 20 && balance > 500) → evaluated on Bob(17): 17>20 is false → Bob blocked
    // Result: 0 executions.
    var rule = builder.from(Ctx::persons)
            .not(scope -> scope
                    .join(Ctx::accounts)
                    .filter((ctx, p, a) -> p.name().equals("Alice") && a.balance() > 500.0))
            .exists(scope -> scope
                    .join(Ctx::accounts)
                    .filter((ctx, p, a) -> p.age() > 20 && a.balance() > 500.0))
            .fn((ctx, p) -> {});

    rule.run(ctx);
    // Alice: blocked by not (name matches). Bob: passes not, blocked by exists (age 17 not > 20).
    assertThat(rule.executionCount()).isEqualTo(0);
}

@Test
public void testLambdaAndChainFormCoexist() {
    // Chain form and lambda form are both callable on the same chain without ambiguity.
    // Chain form: global eval (existing behaviour). Lambda form: per-outer-tuple.
    // This test verifies both compile and run without interference.
    var chainRule = builder.from(Ctx::persons)
            .not()
            .join(Ctx::accounts)
            .filter((Object)(Predicate2<Ctx, Account>)(ctx, a) -> a.balance() > 500.0)
            .end()
            .fn((ctx, p) -> {});

    var lambdaRule = builder.from(Ctx::persons)
            .not(scope -> scope
                    .join(Ctx::accounts)
                    .filter((ctx, p, a) -> a.balance() > 500.0)) // same condition, no outer ref
            .fn((ctx, p) -> {});

    chainRule.run(ctx);
    lambdaRule.run(ctx);
    // Both should have 0 executions — ACC1 has balance 1000 > 500, scope matches, all persons blocked.
    assertThat(chainRule.executionCount()).isEqualTo(0);
    assertThat(lambdaRule.executionCount()).isEqualTo(0);
}
```

- [ ] **Step 2: Verify tests fail to compile**

```bash
/opt/homebrew/bin/mvn clean install -pl permuplate-mvn-examples 2>&1 | grep -E "ERROR|cannot find symbol|not()" | head -20
```

Expected: compilation errors — `not(Consumer)` and `exists(Consumer)` do not exist yet.

- [ ] **Step 3: Add `OuterPlaceholder` and `addOuterPlaceholder()`/`outerArity()` to `RuleDefinition.java`**

Add this inner class immediately after the `TupleSource` interface (around line 48):

```java
/**
 * A mutable fact-source cell for outer-fact injection. One placeholder is registered
 * per outer fact position when building a lambda-scope sub-network. Before evaluating
 * the scope for each outer tuple, the caller injects the outer fact value via
 * {@link #set(Object)}; the cell then yields that value as a single-element tuple.
 */
private static class OuterPlaceholder<DS> implements TupleSource<DS> {
    private Object value;

    void set(Object value) { this.value = value; }

    @Override
    public List<Object[]> tuples(DS ctx) {
        return List.of(new Object[]{ value });
    }
}
```

Add field alongside the other `private final` fields (after `private final List<RuleDefinition<DS>> existences`):

```java
private final List<OuterPlaceholder<DS>> outerPlaceholders = new ArrayList<>();
```

Add two new public methods in the "Builder methods" section, after `addParamsFact()`:

```java
/**
 * Registers a mutable outer-fact placeholder at the next fact position.
 * Called when constructing a lambda-scope sub-network: one placeholder per outer fact.
 * Before each scope evaluation the caller injects the current outer tuple values via
 * {@link #scopeMatches(Object[], Object)}.
 */
public void addOuterPlaceholder() {
    OuterPlaceholder<DS> ph = new OuterPlaceholder<>();
    sources.add(ph);
    outerPlaceholders.add(ph);
    accumulatedFacts++;
}

/**
 * Returns the number of outer-fact placeholder positions registered via
 * {@link #addOuterPlaceholder()}. Zero means chain-form scope (global evaluation).
 */
public int outerArity() {
    return outerPlaceholders.size();
}
```

- [ ] **Step 4: Add `scopeMatches()` to `RuleDefinition.java`**

Add in the "Builder methods" section, after `outerArity()`:

```java
/**
 * Evaluates this scope sub-network for a specific outer tuple. Injects each outer
 * fact value into its placeholder cell, then runs the scope normally. Used by
 * {@link #matchedTuplesFrom} when this sub-network has {@code outerArity() > 0}.
 *
 * @param outerFacts the current outer tuple array (must have length >= outerArity())
 * @param ctx        the data-source context
 * @return true if the scope produces at least one matched tuple
 */
boolean scopeMatches(Object[] outerFacts, DS ctx) {
    for (int k = 0; k < outerPlaceholders.size(); k++) {
        outerPlaceholders.get(k).set(outerFacts[k]);
    }
    return !matchedTuples(ctx).isEmpty();
}
```

- [ ] **Step 5: Update `matchedTuplesFrom()` not/exists filters to route by `outerArity()`**

In `matchedTuplesFrom()`, replace the two `.filter(...)` lines for negations and existences:

```java
// BEFORE:
.filter(facts -> negations.stream()
        .allMatch(neg -> neg.matchedTuples(ctx).isEmpty()))
.filter(facts -> existences.stream()
        .allMatch(ex -> !ex.matchedTuples(ctx).isEmpty()))

// AFTER:
.filter(facts -> negations.stream()
        .allMatch(neg -> neg.outerArity() > 0
                ? !neg.scopeMatches(facts, ctx)
                : neg.matchedTuples(ctx).isEmpty()))
.filter(facts -> existences.stream()
        .allMatch(ex -> ex.outerArity() > 0
                ? ex.scopeMatches(facts, ctx)
                : !ex.matchedTuples(ctx).isEmpty()))
```

- [ ] **Step 6: Build and verify `RuleDefinition` changes compile cleanly (tests still fail — API not added yet)**

```bash
/opt/homebrew/bin/mvn clean install -pl permuplate-mvn-examples -Dmaven.test.failure.ignore=true 2>&1 | grep -E "BUILD|ERROR" | head -10
```

Expected: `BUILD SUCCESS` with test failures (5 new tests fail — methods don't exist yet on generated classes).

- [ ] **Step 7: Commit `RuleDefinition` changes**

```bash
git add permuplate-mvn-examples/src/main/permuplate/io/quarkiverse/permuplate/example/drools/RuleDefinition.java
git commit -m "$(cat <<'EOF'
feat(drools-dsl): add outer-placeholder infrastructure to RuleDefinition

OuterPlaceholder, addOuterPlaceholder(), outerArity(), scopeMatches() enable
per-outer-tuple scope evaluation. matchedTuplesFrom() routes not/exists to
scopeMatches() when outerArity() > 0, preserving existing global-evaluation
path for chain-form scopes (outerArity() == 0).

Closes #123 (partial)
EOF
)"
```

---

## Task 2: JoinBuilder template — `not(Consumer)`, `exists(Consumer)`, `newScopeBuilder()` (TDD)

**Files:**
- Modify: `permuplate-mvn-examples/src/main/permuplate/io/quarkiverse/permuplate/example/drools/JoinBuilder.java`

- [ ] **Step 1: Add the three new methods to `Join0Gate` in `JoinBuilder.java`**

Insert immediately after the existing `scopeTemplate()` method (after line 167), before the `pathTemplate()` method:

```java
/**
 * Lambda-scope not: the outer fact combination is valid ONLY IF the scope produces
 * zero matching tuples. Unlike the chain form ({@code not().join().filter().end()}),
 * the scope predicate here receives ALL outer facts as well as inner facts — enabling
 * type-safe cross-scope references.
 *
 * <p>The scope parameter is a {@code JoinNGate} of the same outer arity. Call
 * {@code scope.join()} and {@code scope.filter()} exactly as you would in the outer
 * chain; predicates see outer facts first, then inner facts:
 * <pre>{@code
 * builder.from(Ctx::persons)
 *     .not(scope -> scope
 *         .join(Ctx::orders)
 *         .filter((ctx, p, o) -> o.customerId().equals(p.name())))
 *     .fn((ctx, p) -> ...);
 * }</pre>
 *
 * <p>Evaluation: per-outer-tuple (one scope evaluation per outer fact combination),
 * unlike the chain form which evaluates globally.
 */
@PermuteSelf
public Join0Gate<Void, DS, A> not(
        @PermuteDeclr(type = "java.util.function.Consumer<Join${i}Gate<Void, DS, ${alphaList}>>")
        java.util.function.Consumer<Join0Gate<Void, DS, A>> scopeFn) {
    RuleDefinition<DS> scopeRd = new RuleDefinition<>("not-scope");
    rd.addNot(scopeRd);
    for (int k = 0; k < rd.factArity(); k++) scopeRd.addOuterPlaceholder();
    scopeFn.accept(newScopeBuilder(scopeRd));
    return cast(this);
}

/**
 * Lambda-scope exists: the outer fact combination is valid ONLY IF the scope produces
 * at least one matching tuple. Scope predicates see all outer facts plus inner facts.
 *
 * <pre>{@code
 * builder.from(Ctx::persons)
 *     .exists(scope -> scope
 *         .join(Ctx::accounts)
 *         .filter((ctx, p, a) -> p.age() > 18 && a.balance() > 500))
 *     .fn((ctx, p) -> ...);
 * }</pre>
 *
 * <p>Evaluation: per-outer-tuple. See {@link #not(java.util.function.Consumer)} for details.
 */
@PermuteSelf
public Join0Gate<Void, DS, A> exists(
        @PermuteDeclr(type = "java.util.function.Consumer<Join${i}Gate<Void, DS, ${alphaList}>>")
        java.util.function.Consumer<Join0Gate<Void, DS, A>> scopeFn) {
    RuleDefinition<DS> scopeRd = new RuleDefinition<>("exists-scope");
    rd.addExists(scopeRd);
    for (int k = 0; k < rd.factArity(); k++) scopeRd.addOuterPlaceholder();
    scopeFn.accept(newScopeBuilder(scopeRd));
    return cast(this);
}

/**
 * Factory: creates a scope builder of the current generated arity backed by the given
 * RuleDefinition. The {@code @PermuteBody} replaces the body with {@code new Join${i}Gate<>()}
 * — this is the only string-template surface in the lambda-scope implementation, required
 * because Java has no syntax for "construct an instance of my own generated class name."
 *
 * <p>END is {@code Void} — the scope builder is discarded when the lambda returns
 * and never calls {@code end()}.
 */
@PermuteSelf
@PermuteBody(body = "{ return new Join${i}Gate<>(null, scopeRd); }")
protected Join0Gate<Void, DS, A> newScopeBuilder(RuleDefinition<DS> scopeRd) {
    return new Join0Gate<>(null, scopeRd); // template placeholder — replaced by @PermuteBody
}
```

- [ ] **Step 2: Also update the Javadoc on the existing `scopeTemplate()` chain-form method to mention the lambda overload exists**

Find the existing Javadoc comment above `scopeTemplate()` and add this note at the end of the `<p>` block:

```java
 * <p>For type-safe access to outer facts inside the scope, prefer the lambda overload:
 * {@link #not(java.util.function.Consumer)} / {@link #exists(java.util.function.Consumer)}.
 * The lambda scope evaluates per outer tuple; the chain form evaluates globally.
```

- [ ] **Step 3: Build the full project to regenerate the JoinBuilder output**

```bash
/opt/homebrew/bin/mvn clean install 2>&1 | tail -20
```

Expected: `BUILD SUCCESS`. The Maven plugin regenerates all JoinN classes including the new `not(Consumer)`, `exists(Consumer)`, `newScopeBuilder()` methods at each arity.

- [ ] **Step 4: Verify generated output has all 6 arities**

```bash
grep -c "public.*not(java.util.function.Consumer" \
  permuplate-mvn-examples/target/generated-sources/permuplate/io/quarkiverse/permuplate/example/drools/JoinBuilder.java
```

Expected: `6` (one per arity, Join1Gate through Join6Gate).

- [ ] **Step 5: Run the new tests**

```bash
/opt/homebrew/bin/mvn test -pl permuplate-mvn-examples -Dtest=RuleBuilderTest#testLambdaNotScopeReferencesOuterFact+testLambdaExistsScopeReferencesOuterFact+testLambdaNotTwoOuterFacts+testChainedLambdaNotThenExists+testLambdaAndChainFormCoexist -q 2>&1 | tail -15
```

Expected: all 5 tests PASS.

- [ ] **Step 6: Run the full test suite to verify no regressions**

```bash
/opt/homebrew/bin/mvn test -pl permuplate-mvn-examples -q 2>&1 | tail -10
```

Expected: all existing tests pass. New tests pass. Zero failures.

- [ ] **Step 7: Commit the template changes**

```bash
git add permuplate-mvn-examples/src/main/permuplate/io/quarkiverse/permuplate/example/drools/JoinBuilder.java
git commit -m "$(cat <<'EOF'
feat(drools-dsl): add lambda-scope not(Consumer)/exists(Consumer) to JoinNGate

not(Consumer<JoinNGate>) and exists(Consumer<JoinNGate>) give scope predicates
typed access to outer facts. The scope IS a JoinNGate of the outer arity backed
by a fresh RuleDefinition with outer-fact placeholders. newScopeBuilder() is the
only @PermuteBody method — needed solely for self-referential class construction.
Chain form unchanged; Java overload resolution picks the right variant at call sites.

Closes #123 (partial)
EOF
)"
```

- [ ] **Step 8: Commit the new tests**

```bash
git add permuplate-mvn-examples/src/test/java/io/quarkiverse/permuplate/example/drools/RuleBuilderTest.java
git commit -m "$(cat <<'EOF'
test(drools-dsl): TDD tests for lambda-scope not()/exists() with outer fact access

5 tests covering: single outer fact in not, single outer fact in exists, two outer
facts in not filter, chained not+exists both referencing outer, and coexistence of
chain form and lambda form on the same chain.

Closes #123 (partial)
EOF
)"
```

---

## Task 3: Documentation

**Files:**
- Modify: `permuplate-mvn-examples/DROOLS-DSL.md`
- Modify: `DECISIONS.md`
- Modify: `permuplate-mvn-examples/src/main/permuplate/io/quarkiverse/permuplate/example/drools/JoinBuilder.java` (Javadoc only — already done in Task 2 Step 2)

- [ ] **Step 1: Update the features table in `DROOLS-DSL.md`**

Find the line:
```
| 3a | `not()`/`exists()` constraint scopes | Complete | `NotScope`, `ExistsScope` |
```

Replace with:
```
| 3a | `not()`/`exists()` constraint scopes | Complete | `NotScope`, `ExistsScope` (chain form); `not(Consumer)`, `exists(Consumer)` (lambda form with outer fact access) |
```

- [ ] **Step 2: Update the "Sandbox simplification" note in `DROOLS-DSL.md`**

Find the paragraph containing:
```
Sandbox simplification: the scope evaluates independently of the specific
outer fact combination (runs against ctx globally).
```

Replace with:
```
**Scope evaluation:** The lambda form (`not(scope -> ...)`, `exists(scope -> ...)`)
evaluates per outer tuple — scope predicates receive all outer facts plus inner facts,
exactly as full Drools beta memory would. The chain form (`.not().join().filter().end()`)
evaluates globally against ctx (a deliberate simplification matching the original sandbox design).
```

- [ ] **Step 3: Add a lambda-scope example to `DROOLS-DSL.md`**

Find the existing chain-form not/exists example (around the `not()` description) and add after it:

```markdown
### Lambda-scope form (with outer fact access)

The lambda overload gives scope predicates typed access to all outer facts:

```java
builder.from(Ctx::persons)                       // Join1First<DS, Person>
    .join(Ctx::accounts)                         // Join2First<DS, Person, Account>
    .filter((ctx, p, a) -> a.ownerId() == p.id())
    .not(scope -> scope                          // scope: Join2Gate<DS, Person, Account>
        .join(Ctx::orders)                       //   → Join3First<DS, Person, Account, Order>
        .filter((ctx, p, a, o) ->               // p, a are outer facts; o is inner
            o.customerId() == p.id()
            && o.amount() > a.balance()))
    .fn((ctx, p, a) -> ...);
```

Java resolves `not()` vs `not(Consumer)` by overload. The chain form remains available
for cases where outer fact access is not needed.
```

- [ ] **Step 4: Add entry to `DECISIONS.md`**

Add this row to the decisions table:

```
| Lambda-scope per-outer-tuple evaluation | `matchedTuplesFrom()` routes not/exists to `scopeMatches(facts, ctx)` when `outerArity() > 0`, preserving the global path for chain-form scopes (`outerArity() == 0`). `OuterPlaceholder` is a mutable `TupleSource` cell injected before each scope evaluation — avoids rebuilding the scope `RuleDefinition` per tuple. |
```

- [ ] **Step 5: Build and run full suite to verify docs changes don't break anything**

```bash
/opt/homebrew/bin/mvn clean install -q 2>&1 | tail -5
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit documentation**

```bash
git add permuplate-mvn-examples/DROOLS-DSL.md DECISIONS.md
git commit -m "$(cat <<'EOF'
docs(drools-dsl): document lambda-scope not()/exists() with outer fact access

- DROOLS-DSL.md: update features table, replace global-eval note with accurate
  description, add lambda-scope example with type trace
- DECISIONS.md: add OuterPlaceholder per-outer-tuple evaluation decision

Closes #123
EOF
)"
```

---

## Task 4: Close issue and verify

- [ ] **Step 1: Run the complete test suite one final time**

```bash
/opt/homebrew/bin/mvn clean install 2>&1 | tail -15
```

Expected: `BUILD SUCCESS`. All tests pass including the 5 new ones.

- [ ] **Step 2: Verify the GitHub issue is closed**

```bash
gh issue view 123 --repo mdproctor/permuplate
```

The final commit message in Task 3 Step 6 references `Closes #123` which auto-closes on push. If working locally without push, close manually:

```bash
gh issue close 123 --repo mdproctor/permuplate --comment "Implemented in $(git rev-parse --short HEAD) — lambda-scope not()/exists() with per-outer-tuple evaluation, 5 TDD tests, docs updated."
```

---

## Self-Review

**Spec coverage:**
- ✅ `not(Consumer<JoinNGate>)` and `exists(Consumer<JoinNGate>)` at all arities — Task 2
- ✅ Scope filter sees outer facts — Task 1 (per-outer-tuple via `scopeMatches`)
- ✅ Chain form unchanged — `outerArity() == 0` takes existing path
- ✅ `newScopeBuilder()` with minimal `@PermuteBody` — Task 2 Step 1
- ✅ 5 TDD tests — Task 1 Step 1 + Task 2 Steps 5-8
- ✅ All docs updated — Task 3
- ✅ All commits reference `#123` — every commit message

**Type consistency:**
- `OuterPlaceholder<DS>` defined in Task 1, used in `scopeMatches()` in same task ✅
- `addOuterPlaceholder()` called in `JoinBuilder.java` Task 2, defined in `RuleDefinition.java` Task 1 ✅
- `newScopeBuilder(RuleDefinition<DS>)` defined and called in Task 2 ✅
- `factArity()` already exists on `RuleDefinition` — used in `not()`/`exists()` body ✅

**Placeholder scan:** No TBDs, no "implement later", no "similar to above" references. All test assertions use concrete expected values derived from the fixture data. All commands include expected output.
