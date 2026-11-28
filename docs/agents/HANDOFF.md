# HANDOFF — 2026-11-28 — UI/UX round 3 (build in progress)

## Approval (recorded 2026-11-28, AskUserQuestion)
- 6-slice plan: approved. Extras (1969 date, empty "@", empty-state, thumbnail, "de <folder>" title): approved.
- Map: text + "use current location" (no online search/key). Grid/list persisted per device. 1 folder per collection.
- Liquid Glass via `#available(iOS 26)` + solid fallback. Build/TestFlight only on explicit owner order. Never merge PR #6 (CI trigger only).
- Slice 5 approved ("Sim, seguir"). RED tests push approved ("Sim, commit + push RED"). Robolectric approved.
- Skill repo sync `lucasouzadev/agent-kit-skill`: CANCELLED by owner ("Esqueça isso. Siga com a fatia 5"). Nothing pushed there.

## State (branch claude/suuvi-ui-ux-round-3-78cvui, base 141ae4b)
- Slices 1–4: done, CI green (slice 4 run 46196992823 on 2cfe5cf: SUCCESS).
- Slice 5 RED: commit 0811b98 (Room + Robolectric test `SavedFolderDaoTest`, SwiftData `SavedFolderTests`). Expected RED. CI watcher running on 0811b98 (verdict pending).
- Slice 5 GREEN work in progress, uncommitted (11 files): Room entity/DAO/DB v6 + MIGRATION_5_6; SwiftData `SavedFolder`; `CollectionView` overlay by id; `CollectionProfileView` editor (name, @place, date); en/pt-BR `folder.*` strings.
- Known gaps: `SuuviApp` onOpen still name-based; ShelfView maps by name; FoldersView not yet overlaid; Android editor/thumbnail/lastUsed not done; `fixtures/folders.json` not done.

## Pending (in order)
1. Read CI verdict for 0811b98 (ci-watcher). Report `CI: <state> <url>`.
2. iOS: `SampleData.folders(usedBy:stored:)` overlay; `ShelfItem.folderId`; ShelfView + FoldersView `@Query SavedFolder`; SuuviApp onOpen by id; lastUsed via `FolderRules.lastUsed`.
3. Android: CollectionScreen uses `dao.savedFolders()`; replace CollectionProfileSheet with editor; strings in values + values-pt-rBR; Peças rows navigable; FoldersScreen thumbnail + lastUsed.
4. `fixtures/folders.json`: hand edit only, only if strictly needed (no json.dump).
5. Verify, commit, push GREEN, watch CI.
6. Slice 6: "@" text + "usar localização atual" -> text + lat/lon. No online search, no key.

## Test list (slice 5)
AUTOMATED (CI only, no local SDK):
- Robolectric `SavedFolderDaoTest.editPersistsNamePlaceAndBaseDate` (Room 5->6 migration path).
- XCTest `SavedFolderTests` (SwiftData in-memory container).
- iOS + Android compile.
PHYSICAL (owner device):
- Editor sheet look (detents, Liquid Glass fallback), date picker, haptic feel.
- Rename propagates to shelf/folders; "de <nome>" title; thumbnail instead of coin.
- Pencil opens editor, not static sheet.

## Risks
- No local SDK: CI is the only compile proof.
- Unproven physical: Liquid Glass look, Picker-in-Menu checkmark, haptic feel.
- Room migration + SwiftData model only provable in CI.
- Kotlin `items` as `gridItems` unverified in CI.
- Slice 4 diff not reviewed line by line.
