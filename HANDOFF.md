# Handover — 2026-04-28 (Ctx-Optional Complete)

**Head commit:** `e4a0343`

---

## What Changed This Session

1. **Sandbox ctx-optional — complete redesign** — replaced ctx-first with
   no-ctx + ctx-at-end across the entire sandbox DSL. Three generated interface
   families now coexist without erasure conflicts:
   - `FunctionalTemplate1` — ctx-first `Consumer/Predicate` (existing, now internal-only)
   - `FunctionalTemplate2` — no-ctx `NCtxConsumer/NCtxPredicate`
   - `FunctionalTemplate3` — ctx-at-end `CtxLastConsumer/CtxLastPredicate`

   All four filter/fn forms available at every arity with no suppressions:
   `filter(a -> ...)`, `filter((a, ctx) -> ...)`, `filter((a, b) -> ...)`,
   `filter((a, b, ctx) -> ...)`. Also fixed `addVariableFilterGeneric` in
   `RuleDefinition` to detect no-ctx predicates by param count. All tests
   and examples migrated. Closes #129.

2. **Vol2 2-source filter design discussions** — confirmed vol2 is correct as-is
   (no-ctx + ctx-at-end, no ctx-first). The ctx-at-end single-fact conflict
   at i=2 is resolved by using `CtxLastPredicate1` (distinct class from
   `NCtxPredicate2`). Vol2 doesn't need changes — it already follows the right model.

3. **Blog revised** — `_posts/2026-04-27-mdp03-what-the-tests-found.md` rewritten
   to replace the wrong i=2 suppression story with the correct erasure explanation.

---

## Open Design Decisions (queued)

- **Maven Central** — parked until asked. See memory.
- **DECISIONS.md gaps** — two patterns not yet documented: `@PermuteFilter`
  single-clone `@PermuteMethod` idiom; `NCtxConsumer`/`CtxLast` naming convention.
  Create an issue before adding.

---

## Immediate Next Steps

1. **DECISIONS.md** — create issue, add two entries: `@PermuteFilter` single-clone
   pattern and `NCtxConsumer`/`CtxLastConsumer` naming for no-ctx/ctx-at-end families.
2. **Next DSL feature or vol2 chapter wrap** — 103 vol2 tests, 305 total, both
   DSLs now clean. Decide whether to continue vol2 or pivot to publish/ship prep.

---

## Notes

*Unchanged — `git show HEAD~1:HANDOFF.md`*
