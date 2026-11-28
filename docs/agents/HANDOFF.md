# HANDOFF — 2026-11-28 — build 3 feedback round R1

## Goal / approval
Owner feedback build 3 (iPhone, TestFlight), 7 items R1.1–R1.7. G1 "yes" 2026-11-28. Order: quick batch → R1.7+R1.1 → spec R1.3+R1.5 (option B). iOS+Android parity; fixtures first for rule changes. New build only on explicit owner order.

## State (verified 2026-11-28)
- Implementation: R1.1/R1.2/R1.4/R1.6/R1.7 in main (PR #3 merged, merge commit e1a6fd8). CI head 3147e57: success (run 46165004946).
- Merge: DONE (PR #3, 2026-11-28 16:48Z).
- Production/TestFlight: build main e1a6fd8 `release` run 46167277661 IN PROGRESS at last check (16:50Z). Not verified.
- Spec R1.3+R1.5: decided in `docs/agents/specs/R1.3-R1.5-solid-from-faces.md` (commit 7686d79). Depth = side silhouette; sides textured from captures; 1 face = prism. Code and fixtures NOT started.
- Branch `claude/affectionate-ramanujan-mt2ud6` = pushed, 7686d79.

## Gates
- Lint/unit/build (iOS, Android): NOT RUN here (no Xcode/SDK); CI run 46165004946 green for PR head; release run pending.
- Android compile of R1.1/R1.7 Swift/Kotlin changes: only proven if release android job passes.
- Device validation (R1.2, R1.4, R1.6, R1.7, R1.1): NOT RUN — owner device pending.

## Next step
Owner "sim" to start fixtures/solid.json, then code iOS+Android. Read release run 46167277661 result.

## Owner tests (PHYSICAL)
- R1.1 reorder faces (long-press), R1.2 footer, R1.4 hero size, R1.6 Formato padrão, R1.7 native search.
- R1.3/R1.5 pending spec build.

## Risks
- R1.4 and R1.6 causes unproven (hypotheses).
- Canary not configured: ask owner once.
