# Handover — 2026-04-27 (Lambda Scope Complete)

**Head commit:** `fc26446`

---

## What Changed This Session

1. **Multi-inner-join lambda scope — sandbox** — 3 new TDD tests prove the cross-product logic already handles multiple inner joins in a scope. No implementation needed. 66 sandbox DSL tests.

2. **Multi-inner-join lambda scope — vol2** — 1 new test (`testLambdaNotScopeTwoInnerJoins`). Passes. 91 vol2 tests total.

3. **Arity-2 outer-fact lambda scope — vol2 (issue #124, now closed)** — Full fix:
   - `@PermuteReturn(when="false")` silently ignored on non-Object return types — root cause documented in garden (GE-20260427-cf8a08)
   - Changed `when="false"` → `when="i == 2"` on path5/path6 stubs in Join2Gate
   - `Join2Gate` and `Join2First` both changed to `from=2, keepTemplate=false` — independent generation, no erasure conflicts
   - `UnitInstance.scopeGuard()` for 2-source rules now wraps `Consumer3` (both outer facts available), not `JoinRightInlet` (right fact only)
   - `testLambdaNotScopeTwoOuterFacts`: Alice blocked (on blocklist), Bob fires — passes end-to-end

4. **`@PermuteConst` new annotation** — already shipped last session; vol2 build now clean.

---

## Open Design Decisions (queued)

*Unchanged — `git show HEAD~1:HANDOFF.md`*

---

## Immediate Next Steps

1. **Maven Central** — group ID decision still queued: `io.github.mdproctor` (fast) vs `io.quarkiverse` (slower).
2. **ctx at end** — vol2 already moved ctx; sandbox deferred. Still the next big DSL change.
3. **Vol2 test coverage** — the existing 91 tests are mostly structural. More execution tests (multi-join, filters, exists) would increase confidence in the reactive model.

---

## Notes

- Vol2 location: `/Users/mdproctor/dev/droolsoct2025/droolsvol2/`, branch `droolsvol2`
- IntelliJ Permuplate plugin: **uninstalled** — leave out while working on vol2
- 3 new garden entries: GE-20260427-cf8a08 (PermuteReturn(when) gotcha), GE-20260427-0e7508 (scopeGuard inlet bug), GE-20260427-5413df (when=i==N technique)
