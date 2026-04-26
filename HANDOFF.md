# Handover — 2026-04-26 (Lambda Scope and Vol2 DSL)

**Head commit:** `c599504`

---

## What Changed This Session

1. **Lambda-scope `not(Consumer)`/`exists(Consumer)` — sandbox** — `not(scope -> scope.join(...).filter((ctx, p, o) -> ...))` now works at all arities 1–6. Scope IS a `JoinNGate` backed by a fresh `RuleDefinition` with outer-fact placeholders. Chain form unchanged. 305 permuplate tests pass.

2. **`@PermuteConst` added to Permuplate** — new annotation + APT + Maven plugin support for field initializer substitution (`@PermuteConst("${i}") int ARITY = 2`). Fixes pre-existing vol2 build failure.

3. **Lambda-scope `not(Consumer)`/`exists(Consumer)` — vol2** — `ScopeGate0<CTX>` through `ScopeGate10` family; `ScopeDescriptor` on `RuleDescriptor`; `UnitInstance.scopeGuard()` evaluates scopes synchronously; `DataSource.asList()` added. 89 vol2 tests pass.

4. **Vol2 unit tests** — `RuleProapgationAndExecutionTest#testLambdaNotScopeBlocksWhenScopeHasMatch` and `testLambdaExistsScopeRequiresMatch` at bottom of `/Users/mdproctor/dev/droolsoct2025/droolsvol2/src/test/java/org/drools/core/RuleProapgationAndExecutionTest.java`.

5. **Docs/garden** — DROOLS-DSL.md updated, DECISIONS.md entry added, 3 forage entries pushed, IDEAS.md created (rename propagation for interpolated `@PermuteDeclr` type strings).

---

## Open Design Decisions (queued)

- **Remove END phantom type** — still queued. Lambda scope doesn't need END (scope builders use `Void`), but the chain form still does. Deferred.
- **ctx at end** — vol2 already moved ctx; sandbox deferred. Big change, separate session.
- **Maven Central** — group ID gate: `io.github.mdproctor` (fast) vs `io.quarkiverse` (slower).

---

## Immediate Next Steps

1. **vol2 scope tests are minimal** — only `CTX3(persons, blocklist)` single-join cases. Consider adding multi-outer-fact scope tests (2 outer facts, chained not+exists).
2. **vol2 scope evaluation is global per outer tuple** — current `scopeGuard()` is wired to the "right inlet" only (single join). Multi-join rules (`sources.size() > 2`) still throw `UnsupportedOperationException`.

---

## Notes

- Vol2 location: `/Users/mdproctor/dev/droolsoct2025/droolsvol2/`, branch `droolsvol2`
- Permuplate IntelliJ plugin: **uninstalled** — leave out while doing vol2 DSL work (rename propagation in annotation strings would cascade unintentionally)
- Vol2 pre-existing 165-error build: **fixed** by `@PermuteConst`

*Everything else unchanged — `git show HEAD~1:HANDOFF.md`*
