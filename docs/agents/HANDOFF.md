# HANDOFF — 2026-11-28 — 3D build step + faces + clean app (PR #2)

## Goal / approval
Owner G1 "yes" 2026-11-28: full flow (≤4 faces; Construindo modelo → Modelo pronto + 3D → Continuar; faces editable; fixtures + DB migration; iOS+Android parity) + extras (raw keys iOS, "teste"→"Teste", saved title).
Owner 2026-11-28: remove mock data, keep one empty default collection "Minha coleção" (id f1), no new create-collection flow. Validate via PR only to trigger CI. Owner merged PR #2 himself/herself at 15:18Z (main 0cd3ee9); not merged by the agent.

## State
- PR #2 MERGED by owner 2026-11-28 15:18Z into main (merge commit 0cd3ee9): https://github.com/lucasouzadev/suuvi/pull/2. Merged ≠ deployed ≠ verified; no new tester build yet.
- Commits: 871b22a feature, 16ee512 mock removal, 0600d8c iOS fix (FaceRules.encode `map(String.init)` on [String] = "Ambiguous use of 'init'").
- CI finding: ci.yml runs only on pull_request / push to main (no workflow_dispatch); feature-branch pushes run nothing.
- CI run 46157162839 (16ee512): iOS FAIL (init ambiguity), rest PASS. Run 46158124633 (0600d8c): tokens+fixtures PASS, android tests+apk PASS, android emulator PASS, iOS tests PASS, iOS screenshot step PASS (job finishing at last check). Artifacts: app-debug-apk, android-screens, ios-screens.
- NOT PROVEN: ios-screens / android-screens artifacts NOT inspected (gh not authenticated here, download failed); no physical device test; Room v5 / SwiftData migration only by CI unit build.

## Leftovers
- "Minha coleção" hardcoded pt-BR (not localized). Empty Shelf/Search/Folders/Recebidas states unverified visually.
- Android raw-key issue (a11y/tier) not located. Empty Tag/Nota check marks; placeholder icon; iOS SDK warning; ASC build 2 never queried.
- seedForCi/DebugSeed and preset "Moeda de Lisboa" left (CI/route only).

## Release (build 3) — DONE (run 46159776782, success)
- Bump `09f8a16` pushed to main (owner chose main). Release run #7 on main: conclusion success (android + ios jobs; job-level logs not read).
- NOT PROVEN: APK/TestFlight build install; TestFlight processing; ci.yml run on main push not checked.
- Owner choice recorded: trailer only `Claude-Session` (no model name in commits).

## Release (build 3) — history (superseded)
- Local commit `09f8a16` chore(release): bump build number (iOS CURRENT_PROJECT_VERSION 2→3, Android versionCode 2→3). NOT PUSHED: owner rule = stop before push on version change.
- No Play Console / App Store authorized.

## Next step
1. Inspect ios-screens / android-screens of run 46158124633 (owner can download from the run page).
2. Owner: order new tester build (version bump = separate commit `chore(release): bump build number`, stop before push).

## Test list
- AUTOMATED: fixture tests (faces, capture) + unit tests iOS/Android; capturebuilt screenshots.
- PHYSICAL: fresh install shows empty Shelf; capture 1–4 photos → Construindo → Modelo pronto + 3D → Continuar → saved into "Minha coleção"; Edit faces replace/remove/reorder/add; Search/Folders/Recebidas empty states; upgrade install keeps old pieces; "teste"→"Teste"; no raw keys.
