# HANDOFF — 2026-11-28 — build 3 feedback round R1 (7 items)

## Goal / approval
Owner tested build 3 (iPhone, TestFlight). 7 items, G1 "yes" 2026-11-28: order quick batch R1.2/R1.4/R1.6 -> R1.7 + R1.1 -> spec R1.3/R1.5 (option B: solid built from the 4 faces, spinning viewer, fix blank preview). iOS+Android parity, fixtures first for rule changes. New build only on explicit owner order.

## Items
- R1.1 M: drag-and-drop reorder of faces in "Nova peca" (FaceRules.move exists; UI + fixtures parity).
- R1.2 XS: "Construir modelo" CTA collides with the "Fotos n/4" counter (CaptureView footer ZStack).
- R1.3+R1.5 L: "Modelo pronto" shows no real result; model must be built from the 4 faces (spec first).
- R1.4 S: unnecessary zoom on "Salvar peca" when the faces carousel is visible.
- R1.6 S: "Formato padrao" switch in Settings does not change (cause not found; systematic-debug).
- R1.7 M: Search sheet not native (NavigationStack + .searchable; drop SampleData mock).

## State
- Done locally (unverified by CI/device): R1.2 + R1.6 (51ce42c, iOS; R1.6 cause = Buttons in List row without .buttonStyle(.plain), hypothesis), R1.7 iOS (NavigationStack + .searchable, SampleData ref removed), R1.1 iOS+Android (long-press drag reorder using FaceRules.move; Android cannot be compiled here, no gradlew).
- R1.7 Android: SampleData mock removed (screen already full-screen Compose; no SDK here, compile via CI only).
- Open: R1.4 (cause not located: HeroStack uses Thumbs (low-res?) scaledToFit in 176x224 above FacesStrip; needs owner clarification), R1.3+R1.5 (spec, option B).
- ci.yml runs only on PR / push main: validating needs a PR (owner decision).
- NOT PROVEN: all of the above (no iOS/Android build run this round).
- Privacy: owner screenshots show a real home/face; never copy into repo/PR.

- R1.4 done as hypothesis: hero card 176x224 -> 128x160 (iOS+Android), approved symptom "foto grande no topo".
- PR #3 open (head 05572d1), ci-watcher running; verdict pending.

## Next step
Read CI verdict (heal red on branch), then spec R1.3/R1.5 option B. Canary not configured: ask owner.
