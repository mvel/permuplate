# Idea Log

Undecided possibilities — things worth remembering but not yet decided.
Promote to an ADR when ready to decide; discard when no longer relevant.

---

## 2026-04-26 — Rename propagation for interpolated class names in @PermuteDeclr type strings

**Priority:** medium
**Status:** active

`@PermuteDeclr(type = "...")` strings containing class family names with `${i}` interpolation (e.g. `"Consumer<Join${i}Gate<Void, DS, ...>>"`) are opaque to the IntelliJ rename processor. `AnnotationStringRenameProcessor` handles simple literal class names but can't match `Join${i}Gate` when renaming `JoinNGate` — it would need to strip the `${...}` segment, match the base name, and reconstruct the updated string.

**Context:** Surfaced when designing the lambda-scope `not()`/`exists()` overloads (2026-04-26), which introduce `@PermuteDeclr` type strings containing parameterised family names.

**Promoted to:**
