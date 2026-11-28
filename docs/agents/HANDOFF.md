# HANDOFF — 2026-11-28 — UI/UX round 3, slice 5 (folder editor persistence)

## Goal
6 fatias de UI/UX round 3 — approved 2026-11-28 by owner: plano de 6 fatias, extras (data 1969, "@" vazio, empty-state, thumbnail, título "de <pasta>"), mapa texto + localização atual (sem busca online/chave), grid/lista persistidos, Liquid Glass com fallback. Fatia 5 aprovada ("Sim, seguir"). Build/TestFlight só por ordem explícita. Nunca mergear PR #6.

## State (verified, with evidence)
- Implementation: partial — fatia 5 Android (editor + Room v6 persistence) feita; iOS overlay e FoldersScreen pendentes — branch `claude/suuvi-ui-ux-round-3-78cvui`, SHA `0c38441`
- Merge: PR #6 open (não mergear) — none for this round
- Production: not confirmed (sem build de loja, não autorizado)
- QA: automated — CI run 46201871961 (sha 0c38441): tokens+fixtures SUCCESS, android (testes + apk) SUCCESS, ios (simulador) SUCCESS, android (emulador) SUCCESS · physical pending: editor sheet visual, date picker, haptic, rename propagando para estante/pastas, título "de <nome>", thumbnail, lápis abre editor

## Decisions (and why)
- Robolectric fixado em SDK 34 (`@Config(sdk = [34])`): default targetSdk 36 não tem android-all resolvível no runner de CI. Causa do FAIL em ca9f749.
- Data base = epoch day UTC; DatePicker millis → `Math.floorDiv(it, DAY_MILLIS)`.
- Upsert de SavedFolder por id (Android `CollectionProfileSheet`).

## Files touched
- android/app/src/test/java/app/suuvi/data/SavedFolderDaoTest.kt — teste RED (0811b98), SDK pin (0c38441)
- android/app/src/main/java/app/suuvi/ui/CollectionScreen.kt — sobrepõe nome/lugar/base date salvos (ca9f749)
- android/app/src/main/java/app/suuvi/ui/CollectionProfileSheet.kt — editor com upsert (ca9f749)
- android/app/src/main/res/values/strings.xml, values-pt-rBR/strings.xml — folder_* strings (ca9f749)
- ios/Suuvi/Screens/CollectionProfileView.swift, SavedFolder SwiftData, SavedFolderTests — (ca9f749)

## Next step (exact, first action)
Aguardar ordem do dono para o restante da fatia 5: iOS `SampleData.folders(usedBy:stored:)` overlay + `ShelfItem.folderId` + ShelfView/FoldersView `@Query SavedFolder` + onOpen por id; Android FoldersScreen thumbnail e lastUsed; `fixtures/folders.json` só se estritamente necessário (edição manual).

## Risks / blocked / owner decisions needed
- Sem SDK local: CI é a única prova de compilação.
- Não provado fisicamente: Liquid Glass, checkmark do Picker, haptics.
- Migração Room 5→6 e modelo SwiftData provados só pelo CI.
- `items` como `gridItems` no Kotlin não verificado em CI além do compile.
- Diff da fatia 4 não revisado linha a linha.
- Decisão do dono: autorizar fim da fatia 5 restante e fatia 6 (localização/texto).
