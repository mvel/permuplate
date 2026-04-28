# Handover — 2026-04-28 (Path API Ctx-Optional + Vol2 Consistency)

**Head commit:** `9086df4`

---

## What Changed This Session

1. **Path API ctx-optional redesign** (`#130`, commits `ac84bdc`, `95e014b`) —
   replaced ctx-first `path(Function2<PathContext<T>, A, ...>, Predicate2<...>)`
   with four clean public overloads in sandbox (`RuleOOPathBuilder`):
   - `path(Function1<A, Iterable<B>>)` — no-ctx, no predicate; method refs work
   - `path(Function1<A, Iterable<B>>, NCtxPredicate1<B>)` — no-ctx both
   - `path(Function2<A, PathContext<T>, Iterable<B>>)` — ctx-at-end, no pred
   - `path(Function2<A, PathContext<T>, Iterable<B>>, CtxLastPredicate1<B, PathContext<T>>)` — ctx-at-end both
   - Rule 3 enforced structurally: ctx in traversal → ctx in predicate
   - `Function1<A, R>` added to sandbox (mirrors vol2)
   - All call sites migrated; 5 new tests covering each overload + method refs

2. **Vol2 consistency** (`#136`, vol2 commit `1ec29cb9`) — same four overloads
   applied to vol2's `Path2` (hardcoded) and `Path3` (template, `keepTemplate=true`).
   `CtxLastPredicate1<A, DS>` added to vol2's function package — needed because
   `Predicate2<B, PathContext<T>>` and `Predicate2<PathContext<T>, B>` have
   the same erasure. `keepTemplate=true` trap: `@PermuteBody` replaces generated
   classes (Path4..6) but not the template class (Path3) — must write real bodies
   in the template class too. `RuleBuilder.path5()` migrated to `Function1`/`Predicate1`.

3. **`pathArray()` and `pathSingle()`** (`#137`, commits `95e014b`, vol2 `dd3a5d21`) —
   additive traversal variants in both sandbox and vol2. Named differently because
   `Function1<A, B[]>` and `Function1<A, Iterable<B>>` have the same erasure.
   Both wrap at DSL layer; zero runtime changes. Applied to both `Path2` and `Path3` template.

4. **Retrospective issues** — created and closed #131–#134 for commits missing issue refs
   (PermuteConst, JoinNGate rename, Jekyll site, ARCHITECTURE accuracy pass);
   noted #123, #114 for remaining lambda-scope commits.

5. **DECISIONS.md** — two new entries: `@PermuteFilter` single-clone `@PermuteMethod`
   idiom; `NCtxConsumer`/`CtxLastConsumer` naming convention.

---

## Open Design Decisions

- **Issue #135** — arity-free `path()` chain with `end()` terminator (ascending
  `PathChainN` classes — no upfront arity declaration, type builds naturally).
  Parked for now; both styles (`pathN()` fixed-arity and `path()` + `end()`) would coexist.
- **Maven Central** — parked until asked. See memory.

---

## Immediate Next Steps

1. Decide next direction: more DSL features, vol2 chapter wrap, or publish/ship prep.
   103 vol2 tests and 305+ sandbox tests all pass; both DSLs consistent.
2. `#135` (arity-free path) when ready — implementable with Permuplate `@PermuteTypeParam`
   generating ascending `PathChainN` classes.

---

## Notes

*Unchanged — `git show HEAD~3:HANDOFF.md` (Notes section)*
