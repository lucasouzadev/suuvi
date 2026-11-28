# HANDOFF — 2026-11-28 — first tester builds (release workflow)

## Goal
Owner order (this execution only): signed Android release APK + iOS build uploaded to TestFlight. No Play Console / App Store publishing.

## State (verified, with evidence)
- Preflight (`.claude/agent-kit/e2e_preflight.py`): PASS. Repo state: PASS. HEAD CI run 55 @ 72cf562: PASS.
- Version: build number 2 (Android versionCode, iOS CURRENT_PROJECT_VERSION), name stays 0.1.0. Last uploaded build assumed 1 — owner to confirm.
- Branch `claude/affectionate-ramanujan-mt2ud6` pushed: 0877847 (release workflow + env-driven signing), a37cffe (chore(release): bump build number). Not merged, no PR.
- APK: NOT RUN (container has no Android SDK, no keystore). TestFlight: NOT RUN (Linux, no Xcode).
- Branch CI: background watch started on a37cffe; verdict pending.

## Decisions (and why)
- Build via CI: `.github/workflows/release.yml`, `workflow_dispatch` only, fail-closed on missing secrets. Owner chose this because the container cannot build either platform.
- Signing only through env/GitHub Secrets; keystore, .p8 and keystore.properties are gitignored and never committed.

## Files touched
- android/app/build.gradle.kts (signingConfig from env/keystore.properties, versionCode 2)
- ios/project.yml (MARKETING_VERSION, CURRENT_PROJECT_VERSION 2, ITSAppUsesNonExemptEncryption NO)
- .github/workflows/release.yml (new), .gitignore (secret patterns)

## Next step (exact, first action)
Owner adds GitHub Secrets (names only): SUUVI_KEYSTORE_BASE64, SUUVI_KEYSTORE_PASSWORD, SUUVI_KEY_ALIAS, SUUVI_KEY_PASSWORD, APPLE_TEAM_ID, ASC_KEY_ID, ASC_ISSUER_ID, ASC_API_KEY_BASE64. Then dispatch workflow `release` on the branch (or after merge) and record APK SHA-256 + apksigner result + TestFlight build/processing state.

## Risks / blocked / owner decisions needed
- Gradle signing block and release.yml are UNTESTED until the first run (no SDK/Xcode locally).
- iOS automatic signing via API key may need the bundle id app.suuvi.Suuvi registered and an App Store Connect app record.
- NOT PROVEN: real APK install, TestFlight open, camera and real cutout.

## Physical test list
- Install the signed APK on a real Android; open, create a piece with camera, lift cutout, open Viewer.
- Install the TestFlight build on a real iPhone; same flow; toggle smooth/low-poly, relaunch.
- Earlier pending items from roadmap 1–4 (long-press Edit/Delete, number not reused, Shelf daily card with note).
