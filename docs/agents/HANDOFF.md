# HANDOFF — 2026-11-28 — UI/UX round 3 (planning; no edits yet)

## Goal / approval
R2 + 4-face solid: approved, built, MERGED (PR #4 → main f8bcc54, owner merged).
Owner order 2026-11-28: TestFlight build only (no Play Console). Release run 46175291240 (ios) = success.
Round 3 (owner device QA, 6 groups): NOT approved yet. Needs triage + plan + owner "yes" before any edit.

## State
- Implementation: R2.1–R2.8 + solid slices 1–3 in main. CI run 46173260346 success.
- Production/TestFlight: build from 2055fdf uploaded (release run success). QA on device: owner testing.
- Branch `claude/affectionate-ramanujan-mt2ud6` == merged PR head; start round 3 from origin/main.

## Round 3 list (owner, 2026-11-28)
1 Collection screen: icons on Editar/Apagar; "i" -> pencil or "…"; "Adicionar peça" tinted + iOS Liquid Glass.
2 Collection sheet: editable title; editable "@" place (native map) and date (picker); Peças rows navigable.
3 Shelf: remove version label on all screens; Inbox -> "…" menu (Grid/List, list default); iOS "Criar" tinted Liquid Glass.
4 Pastas: create and manage folders.
5 Search: flat X button (iOS Liquid); chips must fit long text.
6 Haptics: map and apply to all interactive controls (central helper per platform).
Extras SEEN, unapproved: date 31/12/1969 on sheet; empty "@"; shelf empty-state with pieces present;
coin icons instead of piece thumbnails; "de Minha coleção" title string.
Baton prompt for the next session: scratchpad `baton-ui-round3.md` (not committed).

## Next step
Owner answers plan/option questions; then triage order (quick wins batch first), tests/fixtures first, iOS+Android parity.

## Risks
- Compile/tests only provable in CI (no SDK here).
- Liquid Glass needs iOS 26 API: fallback required below it.
- Map picker must keep nothing leaving the device (no API key/backend).
- R2.1 cause INFERRED; side/back skins and curved-wall projection need device check.
- Stale scheduled task trig_01MC4yT3PMLSX1hhxXRf25ip: owner may cancel.
