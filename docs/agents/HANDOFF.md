# HANDOFF — 2026-11-28 — flow review round R2

## Goal / approval
Owner sent a 75 s recording of the flow (capture → build → Salvar peça). Findings R2.1–R2.8 (media kept out of repo).
Owner "yes" 2026-11-28: "Bugs+ajustes, depois 3D". Scope, in order:
1. One batch iOS+Android with tests: R2.1, R2.3, R2.4, R2.5, R2.6, R2.7, R2.8.
2. Then fixtures/solid.json, then the 4-face solid (R1.5/R2.2, spec `docs/agents/specs/R1.3-R1.5-solid-from-faces.md`).
No new build/TestFlight without explicit owner order. No PR unless asked.

## State
- Branch `claude/affectionate-ramanujan-mt2ud6`; main = e1a6fd8.
- Implementation step 1 (R2 batch): DONE in code — 301fad4 + ledger 26ba810, pushed. CI for 26ba810: PENDING (ci-watcher).
- Implementation step 2, slice 1: fixtures/solid.json + `SolidRules` (sideIndices, depth from side silhouette) iOS+Android with fixture tests. Python mirror PASS; platform tests NOT RUN locally (CI only).
- QA (device): NOT RUN. Production: no new build.
- Rework ledger: `docs/agents/REWORK_LEDGER.md` (R1.3→R2.1 viewer, R1.4→R2.3 faces overflow).

## Next step
Slice 2: wire `SolidRules.depth` into the solid build — front contour height from faces[0], side boxes from
`CaptureRules.alphaBounds` of faces[1]/[2]; fallback to current depth when nil. Slice 3: side textures.

## Risks
- R2.1 cause only INFERRED (simulator cannot reproduce cutout); confirm on device.
- Canary not configured. Stale scheduled task trig_01MC4yT3PMLSX1hhxXRf25ip: owner may cancel.
