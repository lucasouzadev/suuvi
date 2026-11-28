# HANDOFF — 2026-11-28 — first tester builds (release workflow)

## Goal
Owner order (this execution only): signed Android release APK + iOS build uploaded to TestFlight. No Play Console / App Store publishing.

## State (verified, with evidence)
- Android: run 46145643895 (main 74c6719) and run 46146062979 (7a7fbf6) job `android` SUCCESS (tests, assembleRelease, apksigner verify + SHA-256 step PASS per watcher report). APK SHA-256 and artifact not re-read: NOT PROVEN.
- iOS: archive PASS on both runs. Export + upload FAIL on both runs (exit 70).
  - Run 46145643895: missing CFBundleIconName, no UISupportedInterfaceOrientations (90474, 90713, 90022/90023).
  - Run 46146062979 (fix 7a7fbf6: CFBundleIconName + orientations): now `UIInterfaceOrientationPortrait` only reported for UISupportedInterfaceOrientations (90474). The `~ipad` key did not reach the general key; iPad needs all four orientations on the general key.
- Build number 2. App never had a build (owner confirmed), so no collision.
- ASC: app record exists (id 6840325135, bundle app.suuvi.Suuvi). No builds yet.
- Fix attempts used: 1 (7a7fbf6). Owner rule: 1 mechanical attempt, then stop and report. Stopped.

## Decisions (and why)
- Build via CI: `.github/workflows/release.yml`, `workflow_dispatch` only. Container has no Xcode/Android SDK.
- Signing only via env/GitHub Secrets. Keystore, .p8, keystore.properties gitignored, never committed.

## Files touched
- android/app/build.gradle.kts (signing from env/keystore.properties, versionCode 2; ba75a6d import fix)
- ios/project.yml (MARKETING_VERSION 0.1.0, CURRENT_PROJECT_VERSION 2, ITSAppUsesNonExemptEncryption NO, CFBundleIconName, orientations 7a7fbf6)
- .github/workflows/release.yml (on main via PR #1), .gitignore (secret patterns)

## Next step (exact, first action)
Owner picks the iOS orientation fix (see question). Then: edit `ios/project.yml` (general key, all four orientations), commit, push feature branch, dispatch `release` on the feature branch, read iOS export log.

## Risks / blocked / owner decisions needed
- iOS export still BLOCKED by orientation key (1 attempt used).
- iOS SDK warning: built with iOS 26.5 SDK; iOS 27 SDK needed from April 2027.
- NOT PROVEN: APK install, TestFlight processing/open, camera and cutout on device.

## Physical test list
- AUTOMATED: release run on feature branch (android + ios export).
- PHYSICAL: install signed APK on real Android (camera, cutout, Viewer). Install TestFlight build on iPhone (smooth/low-poly, relaunch). Roadmap 1–4 pending (long-press Edit/Delete, number not reused, Shelf daily card with note).
