# Handover — 2026-04-27 (Vol2 DSL Completion)

**Head commit:** `a9aede8`

---

## What Changed This Session

1. **3+ source pattern execution — vol2** — delta evaluation in `UnitInstance.wireHead()`: when fact F is added to source K, fire only combinations where source K=F; other slots snapshot via `asList()`. Matches RETE semantics without RETE infrastructure. 2 new TDD tests. Also fixed pre-existing bug: `Join2First.filter(Predicate${i+1})` was a stub that never called `storeFilter`.

2. **Chain-form not()/exists() — vol2** — `ChainScope<END, CTX>` with `join()`, `filter()`, `end()`. Uses same `ScopeDescriptor`/`scopeHasMatch` infrastructure as lambda form with `globalEval=true` (global not per-tuple). 2 new tests.

3. **ctx-optional on all builder methods — vol2** — `ifn(Consumer1<B>)`, `ifn(Consumer2<B, Context<CTX>>)`, `filter(Predicate1<B>)`, `filter(PredicateN<facts>)`, `filter(PredicateN+1<facts, ctx>)`. Wrapping at store time keeps hot path unchanged. Key complications:
   - Erasure conflict at arity n=2: suppressed single-fact ctx-first at n=2 via `when="n != 2"` to make room for no-ctx all-facts
   - `invokePredicate` updated to detect ctx-first vs no-ctx via `m.getParameterCount()` — routes accordingly, zero branching in hot path
   - sed overfitting: path callback lambdas `(ctx, b) -> b.pages()` wrongly stripped; fixed manually

4. **Issue #124 closed** — keepTemplate restructuring for vol2 gate classes fully resolved.

**Vol2 total: 94 tests, all passing.**

---

## Open Design Decisions (queued)

- **Maven Central** — `io.github.mdproctor` (fast) vs `io.quarkiverse` (slower). Still the adoption gate.
- **ctx at end / optional in sandbox** — done in vol2; sandbox still has ctx-first everywhere. Large but mechanical change when ready.
- **Vol2 3+ outer source scope** — `scopeGuard` for 2-source rules now passes both outer facts via `Consumer3`. For 3+ source outer rules, scope checking uses the full combinations array from `evaluateAllCombinations`. Not yet tested with scope.

---

## Immediate Next Steps

1. **Maven Central decision** — one decision, no code, unblocks adoption.
2. **Vol2 test coverage expansion** — 94 tests is good; multi-join scope, 3-source + not/exists, more filter combinations would increase confidence.
3. **Sandbox ctx-optional** — port the vol2 API pattern to the sandbox DSL.

---

## Notes

- Vol2 location: `/Users/mdproctor/dev/droolsoct2025/droolsvol2/`, branch `droolsvol2`
- IntelliJ Permuplate plugin: **uninstalled** — leave out while working on vol2
- 3 new garden entries: GE-20260427-c94b12, GE-20260427-23f4a7, GE-20260427-226217 (all jvm/)
