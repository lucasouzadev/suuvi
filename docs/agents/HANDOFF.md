# HANDOFF — 2026-11-29 — UI/UX round 3, slices 5–6 (CI PASS)

## Goal
6 fatias de UI/UX round 3 — approved 2026-11-28 by owner (plano de 6 fatias, extras, mapa texto + localizacao atual). Fatia 6 aprovada 2026-11-29 ("Siga sim"): botao "usar localizacao atual" so na peca, texto = nome do geocoder do sistema, guarda lat/lon. Build/TestFlight so por ordem explicita. Nunca mergear PR #6.

## State (verified, with evidence)
- Fatia 5: done, CI PASS run 46203851508 (sha 0cbd026), 4 jobs SUCCESS. iOS overlay por id ja existia; Android Shelf/Pastas sobrepostas em 0cbd026.
- Fatia 6: done, CI PASS run 46216795021 (sha 35e93cc), 4 jobs SUCCESS. Copy de privacidade atualizado em f660bf9: CI PASS run 46218422638, 4 jobs SUCCESS.
- Merge: PR #6 open (nao mergear). Production: not confirmed.
- QA: automated PASS (LocationFixtureTest/Tests, Room v7, SwiftData lat/lon, compile iOS+Android, emulador) · physical pending: permissão, geocoder, preenchimento, reabrir peça, migração 6→7.

## Decisions (and why)
- Geocoder do sistema (rede Apple/Google) escolhido pelo dono; excecao registrada em OWNER_DECISIONS 2026-11-29. Texto de privacidade novo escolhido pelo dono ("Suas peças ficam neste aparelho. Só ao usar a localização atual…").
- Fallback sem nome do geocoder: "lat, lon" com 2 casas (LocationRules.coordinateText).
- Digitar por cima do lugar solta as coordenadas (lat/lon = null).
- Permissao so aproximada (Android ACCESS_COARSE_LOCATION; iOS WhenInUse). Sem Play Services.

## Files touched
- fixtures/location.json + LocationFixtureTest.kt + LocationFixtureTests.swift — regras compartilhadas (placeName, coordinateText, validCoordinate)
- android: LocationRules.kt, services/LocationService.kt, SavedPiece lat/lon, Room v7 + MIGRATION_6_7, DAO updateSavedPieceLocation, EditScreen botao, manifest, strings
- ios: LocationRules.swift, Services/LocationService.swift, SavedPiece lat/lon, EditView botao, project.yml (NSLocationWhenInUseUsageDescription), Localizable.strings

## Next step (exact, first action)
Aguardar aceite físico da fatia 6 pelo dono. Próximo passo de código só com ordem: fatia 5 restante (thumbnail no card de pasta, fixtures/folders.json) ou nova fatia.

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Permissao, geocoder e fluxo de localizacao so provaveis no aparelho.
- Declaração de privacidade (App Store Connect e Play Console): dono faz; localização aproximada, App Functionality, opcional.
- Thumbnail no card de pasta + `thumbnail` em fixtures/folders.json (fatia 5): implementados, aguardando CI do commit seguinte a bfeddb4. Físico: miniatura da peça mais recente aparece no card; sem foto fica o emoji.
- App Store Connect: sem acesso nesta sessao; ajustes de permissao/privacidade (Nutrition Label, Info) la sao do dono. Nova chave de localizacao exige revisar a declaracao de privacidade.
