# HANDOFF — 2026-11-28 — flow review round R2, 4-face solid slice 3

## Goal / approval
Owner sent a 75 s recording of the flow (capture → build → Salvar peça). Findings R2.1–R2.8 (media kept out of repo).
Owner "yes" 2026-11-28: "Bugs+ajustes, depois 3D". Scope, in order:
1. One batch iOS+Android with tests: R2.1, R2.3–R2.8. DONE.
2. fixtures/solid.json, then the 4-face solid (R1.5/R2.2, spec `docs/agents/specs/R1.3-R1.5-solid-from-faces.md`).
Owner decision 2026-11-28 (slice 3): "Traseira + laterais" — faces[3] on the back cap (mirrored); faces[1]/faces[2]
projected along x onto the left (-x) / right (+x) walls; slight distortion on curved walls accepted.
No new build/TestFlight without explicit owner order. Owner chose "Abrir PR" (CI only, agent never merges).

## State
- Branch `claude/affectionate-ramanujan-mt2ud6`; main = e1a6fd8.
- Pushed: 301fad4 (R2 batch), 26ba810 (ledger), 38f6c09 (slice 1: solid.json + SolidRules), 7c10606 (slice 2: depth from sides).
- Slice 3 (this commit): fixtures viewer.json (planeAffine, backPlane, sidePlane, region) + solid.json (back);
  ViewerRules/SolidRules iOS+Android; ShapeLoader skins (back/left/right); viewers draw per-region textured paths;
  callers pass all `faces`. Python mirror PASS. Platform tests: NOT RUN locally (no SDK).
- PR #4 open (head 40de97a → main): https://github.com/lucasouzadev/suuvi/pull/4 — not merged; merge is the owner's call.
- CI: PENDING on PR #4 (ci-watcher running). Last green before: 3147e57 https://github.com/lucasouzadev/suuvi/actions/runs/46165004946
- QA (device): NOT RUN. Production: no new build.

## Next step
Read CI verdict on PR #4; heal red on the branch. Then owner device check of R2 fixes + slice 3; owner merges.

## Risks
- R2.1 cause only INFERRED; confirm on device.
- Side mapping (faces[1] → -x wall) and mirrored back need device check; curved-wall projection approximate.
- Painter sort uses each merged region's mean depth; may misorder vs plain triangles on concave shapes.
- Swift/Kotlin compile only proven in CI.
- Stale scheduled task trig_01MC4yT3PMLSX1hhxXRf25ip: owner may cancel.
