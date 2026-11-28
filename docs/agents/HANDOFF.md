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
- Main has build 3 (09f8a16, release run 46159776782 success). Branch claude/affectionate-ramanujan-mt2ud6. No edits yet this round.
- NOT PROVEN: any fix; Android behavior (screenshots are iOS only).
- Privacy: owner screenshots show a real home/face; never copy into repo/PR.

## Next step
Build R1.2, R1.4, R1.6 (iOS + Android), tests, push, watch CI.
