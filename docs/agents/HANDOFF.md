# HANDOFF — 2026-11-28 — UI/UX round 3 (build in progress)

## Approval (recorded 2026-11-28, AskUserQuestion)
- 6-slice plan: approved. Extras (1969 date, empty "@", empty-state, thumbnail, "de <folder>" title): approved.
- Map: text + "use current location" (no online search/key). Grid/list persisted per device. 1 folder per collection.
- Liquid Glass via `#available(iOS 26)` + solid fallback. Build/TestFlight only on explicit owner order. Never merge PR #6 (CI trigger only).

## State (branch claude/suuvi-ui-ux-round-3-78cvui, base 141ae4b, head c07960d)
- Slice 1 (search/footer/extras) + 2 (haptics): done, CI green (run 46194251924).
- Slice 3 (Collection icons, pencil, tinted add button): done, CI green (run 46195800007, head 690c5d3).
- Slice 4 (Shelf "..." menu Grid/List persisted per device, default list; tinted Create button): committed + pushed c07960d; CI pending.
- Known gaps: pencil still opens static profile sheet until slice 5; "de Minha coleção" + coin->thumbnail rows need real folders (slice 5).
- CI runs only on PR and push to main; PR #6 is the trigger.

## Next step
Slice 5: fixtures/folders.json first (create/rename/delete, 1 folder per collection), SwiftData SavedFolder + Room entity/migration, editable sheet (title, "@" place, date picker), Peças rows navigable. Then slice 6 (place text + "use current location", lat/lon).

## Risks
- No local SDK: CI is the only compile proof.
- Unproven physical: Liquid Glass look, Picker-in-Menu checkmark with image labels, haptic feel.
- Room migration + SwiftData model only provable in CI.
