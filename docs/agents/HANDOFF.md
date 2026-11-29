# HANDOFF — 2026-11-29 — UI/UX round 3, slice 6 (lugar por localizacao)

## Goal
6 fatias de UI/UX round 3 — approved 2026-11-28 by owner (plano de 6 fatias, extras, mapa texto + localizacao atual). Fatia 6 aprovada 2026-11-29 ("Siga sim"): botao "usar localizacao atual" so na peca, texto = nome do geocoder do sistema, guarda lat/lon. Build/TestFlight so por ordem explicita. Nunca mergear PR #6.

## State (verified, with evidence)
- Fatia 5: done, CI PASS run 46203851508 (sha 0cbd026), 4 jobs SUCCESS. iOS overlay por id ja existia; Android Shelf/Pastas sobrepostas em 0cbd026.
- Fatia 6: implementada, ainda sem CI — branch `claude/suuvi-ui-ux-round-3-78cvui`. Ver SHA no git log.
- Merge: PR #6 open (nao mergear). Production: not confirmed.
- QA: automated pending (CI do commit da fatia 6) · physical pending.

## Decisions (and why)
- Geocoder do sistema (rede Apple/Google) escolhido pelo dono; excecao registrada em OWNER_DECISIONS 2026-11-29.
- Fallback sem nome do geocoder: "lat, lon" com 2 casas (LocationRules.coordinateText).
- Digitar por cima do lugar solta as coordenadas (lat/lon = null).
- Permissao so aproximada (Android ACCESS_COARSE_LOCATION; iOS WhenInUse). Sem Play Services.

## Files touched
- fixtures/location.json + LocationFixtureTest.kt + LocationFixtureTests.swift — regras compartilhadas (placeName, coordinateText, validCoordinate)
- android: LocationRules.kt, services/LocationService.kt, SavedPiece lat/lon, Room v7 + MIGRATION_6_7, DAO updateSavedPieceLocation, EditScreen botao, manifest, strings
- ios: LocationRules.swift, Services/LocationService.swift, SavedPiece lat/lon, EditView botao, project.yml (NSLocationWhenInUseUsageDescription), Localizable.strings

## Next step (exact, first action)
Ler o veredito de CI do commit da fatia 6; se falhar, corrigir na mesma branch (max 2 tentativas por causa).

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Permissao, geocoder e fluxo de localizacao so provaveis no aparelho.
- "Tudo fica neste aparelho." (Configuracoes) deixa de ser verdade quando o geocoder e usado: decidir o texto.
- Thumbnail no card de pasta e fixtures/folders.json (fatia 5) ficaram de fora.
- App Store Connect: sem acesso nesta sessao; ajustes de permissao/privacidade (Nutrition Label, Info) la sao do dono. Nova chave de localizacao exige revisar a declaracao de privacidade.
