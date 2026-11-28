# HANDOFF — 2026-11-28 — build 3D model step + faces (tester feedback)

## Goal
Owner feedback after testing build 2: no 3D build step after capture, no success screen, faces not visible/editable.
Owner approved G1 ("yes", 2026-11-28): full flow (≤4 faces stored; Construindo modelo → Modelo pronto with 3D preview; faces visible + editable in Edit: replace/remove/reorder; fixture + DB migration; iOS+Android parity, fixtures first) + extras (raw keys tier.coin / a11y.status.ready on iOS Details, "teste" vs "Teste" capitalization, saved screen title).

## State
- Commit 871b22a pushed on claude/affectionate-ramanujan-mt2ud6 (not merged, no PR).
- Done both platforms: FaceRules (+fixtures/faces.json), CaptureStage (fixtures/capture.json), faces column (Room v5 MIGRATION_4_5 / SwiftData optional), FacesStrip, CaptureView/Screen stages, Viewer `embedded`, EditView/EditScreen faces editing, saved title, capitalization write-back, pt-BR/en strings, CI routes `capturebuilt`.
- NOT PROVEN: nothing compiled locally (no Xcode/Android SDK). CI result pending (ci-watcher running in background). Android raw-key issue not located (iOS cause fixed).

## Leftovers (owner-approved to defer)
- Empty Tag/Nota check marks; sample data in tester build; placeholder app icon (#F2B45A).
- iOS SDK warning (iOS 27 SDK from Apr 2027). ASC build 2 processing never queried.
- Merge of feature branch to main: needs owner approval. New tester build/release only on explicit owner order.

## Next step
1. Read ci-watcher verdict; self-heal compile errors (fixer-lite, max 2 per cause).
2. Review ci screenshots ios/android-capturebuilt.png.
3. Owner: approve merge; order new tester build if wanted.

## Test list
- AUTOMATED: unit/fixture tests (faces, capture stage) iOS+Android in CI; capturebuilt + editpiece screenshots.
- PHYSICAL: capture 1–4 photos → Criar modelo → Construindo → Modelo pronto + 3D → Continuar → saved screen title; Edit: replace/remove/reorder/add face, save, reopen; Lisboa Details tab no raw keys; "teste" → "Teste" consistent; upgrade install keeps old pieces (migration).
