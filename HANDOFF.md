# Handover — 2026-04-27 (Filter Bug and Sandbox Ctx-Optional)

**Head commit:** `03fd8f5`

---

## What Changed This Session

1. **Vol2 test coverage — 94→103 tests** — 9 new tests across: ctx-at-end filter/ifn
   forms, lambda exists/not with 2 and 3 outer facts (new CTX6 record), remove from
   3-source rule, 2-source all-facts post-join filter, and chained per-inlet + post-join
   filters + ctx-at-end all-facts.

2. **Fixed vol2 2-source all-facts post-join filter** — `wireHead()` 2-source path
   called `subscribeWithFilter()` which blindly cast all filters to `Predicate2`,
   ClassCasting any multi-fact predicate. Fix: `isMultiFactFilter()` detects
   `paramCount > 2` and wraps the filter into the join consumer instead. Single-fact
   filters (`Predicate2`) continue via the per-inlet path unchanged.
   Files: `UnitInstance.java` — closes #126.

3. **Sandbox ctx-optional — additive NCtxConsumer/NCtxPredicate families** —
   `FunctionalTemplate2.java` generates `NCtxConsumer1..6` and `NCtxPredicate1..6`
   (no-ctx, different class = different erasure). Added alongside existing ctx-first
   `fn()`/`filter()` overloads — fully additive, no breaking changes.
   No-ctx all-facts filter suppressed at i=2 (2-param lambda ambiguity with
   `filterLatest`). 5 new sandbox tests. Closes #127.

4. **Issues workflow** — CLAUDE.md updated: every commit must reference a GitHub issue.
   Issues #125–#128 created and closed this session.

5. **Garden** — 2 new entries: GE-20260427-5c5bab (`@PermuteFilter` silently ignored
   on plain methods + single-clone fix), GE-20260427-68030c (new interface families
   to bypass erasure conflicts).

---

## Open Design Decisions (queued)

- **Maven Central** — parked until asked. See memory.
- **DECISIONS.md gaps** — two new patterns not yet in DECISIONS.md: `@PermuteFilter`
  single-clone `@PermuteMethod` idiom; `NCtxConsumer`/`NCtxPredicate` naming convention
  for no-ctx sandbox interfaces.

---

## Immediate Next Steps

1. **Add to DECISIONS.md** — two entries: the `@PermuteFilter`+single-clone idiom and
   the `NCtxConsumer`/`NCtxPredicate` naming. Create an issue first.
2. **Vol2 next feature** — test coverage is solid at 103. Decide what DSL feature comes
   next or whether to wrap the vol2 chapter and publish the blog series.

---

## Notes

- Vol2 location: `/Users/mdproctor/dev/droolsoct2025/droolsvol2/`, branch `droolsvol2`
- IntelliJ Permuplate plugin: **uninstalled** — leave out while working on vol2
- Sandbox: `permuplate-mvn-examples`, 131 tests passing, 305 total across full build
