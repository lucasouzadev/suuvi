# HANDOFF — 2026-11-28 — first tester builds (release workflow)

## Goal
Owner order (this execution only): signed Android release APK + iOS build uploaded to TestFlight. No Play Console / App Store publishing.

## State (verified, with evidence)
- Release run 46147269665 (branch claude/affectionate-ramanujan-mt2ud6, head d7d22a2) conclusion: success.
  - android (apk release assinado): success (unit tests, assembleRelease, signature + SHA-256 step, artifact upload).
  - ios (archive + TestFlight): success (archive, export + upload to TestFlight, artifact upload).
- Previous iOS blockers resolved in order: CFBundleIconName (7a7fbf6), all four orientations on general key (a882182), AppIcon PNG set (d7d22a2).
- Build number 2, version 0.1.0. App never had a build before, so no collision.
- ASC: app record id 6840325135, bundle app.suuvi.Suuvi.
- NOT PROVEN: ASC build processing state (not queried via API), APK SHA-256 value and apksigner output not re-read from artifact by me.

## Decisions (and why)
- Build via CI: `.github/workflows/release.yml`, `workflow_dispatch` only. Container has no Xcode/Android SDK.
- Signing only via env/GitHub Secrets. Keystore, .p8, keystore.properties gitignored, never committed.
- Dispatched on feature branch (not main) for the icon fix; main still at 74c6719 + no new merge.

## Files touched
- android/app/build.gradle.kts (signing from env/keystore.properties, versionCode 2; ba75a6d import fix)
- ios/project.yml (MARKETING_VERSION 0.1.0, CURRENT_PROJECT_VERSION 2, ITSAppUsesNonExemptEncryption NO, CFBundleIconName, orientations)
- ios/Suuvi/Assets.xcassets/AppIcon.appiconset (Contents.json + 18 PNGs, placeholder icon in accent color #F2B45A; replace with real artwork before store release)
- .github/workflows/release.yml (on main via PR #1), .gitignore (secret patterns)

## Next step (exact, first action)
1. Owner: confirm TestFlight build 2 appears in App Store Connect (processing may take minutes). Optional: query ASC API for processing state.
2. Merge `claude/affectionate-ramanujan-mt2ud6` into main only with owner approval (main still lacks fixes 7a7fbf6..d7d22a2).
3. Replace placeholder app icon with real artwork before any wider tester build.

## Risks / blocked / owner decisions needed
- Placeholder app icon (generated, not designed) — must be replaced before wider distribution.
- iOS SDK warning: built with iOS 26.5 SDK; iOS 27 SDK needed from April 2027.
- NOT PROVEN: TestFlight processing/open, APK install, camera and cutout on device.

## Physical test list
- AUTOMATED: release run 46147269665 (green). ASC processing check (pending).
- PHYSICAL: install signed APK on real Android (camera, cutout, Viewer). Install TestFlight build on iPhone (smooth/low-poly, relaunch). Roadmap 1–4 pending (long-press Edit/Delete, number not reused, Shelf daily card with note).
