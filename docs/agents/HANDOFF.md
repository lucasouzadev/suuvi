# HANDOFF — 2026-12-01 — Mural de memorias (parede 2,5D), fatia 2

## Goal
Mural: parede 2,5D com as memorias de todas as colecoes. Aprovado 2026-12-01 pelo dono ("Pode seguir", leitura: proximo passo do plano, Polaroid primeiro). Build/TestFlight e merge so por ordem explicita.

## State (verified, with evidence)
- Branch `claude/suuvi-mural` (de main `2d61e80`): regras + fixture + tela nas duas plataformas + entrada no cabecalho da Shelf. Aguardando CI (PR em rascunho). Nunca compilada localmente (sem SDK).
- Polaroid: `claude/suuvi-polaroid-format` (PR #9, rascunho), CI PASS em `33a4127` (run 46700746662, tentativa 2). Nao mergeado.
- PR #8 (fotogrametria): parado em rascunho; nao mergear.
- Nenhum build de TestFlight desde `96c21e4` (main). O release de `4e8fea9` foi cancelado por infra.

## Decisions (and why)
- Parede 2,5D: 2 colunas, cada peca inclinada como na Colecao (CollectionRules.tilt), com sombra. Sem arrastar nem giroscopio nesta fatia.
- Layout sem posicoes guardadas: a ordem vem de createdAt (mais nova primeiro). Sem migracao nova.
- Entrada: icone de grade no cabecalho da Shelf (ic_layout_grid, mesmo icone do modo grade da Colecao).

## Files touched
- fixtures/wall.json + WallFixtureTest.kt + WallFixtureTests.swift; domain/WallRules (Kotlin e Swift)
- android: ui/MuralScreen.kt, ui/components/HeaderBar.kt, ui/ShelfScreen.kt, MainActivity.kt (Screen.MURAL), strings
- ios: Screens/MuralView.swift, Components/HeaderBar.swift, Screens/ShelfView.swift, SuuviApp.swift (Route.mural), strings

## Next step (exact, first action)
Ler o CI do PR do mural; se falhar, corrigir na mesma branch (max 2 tentativas por causa). Depois: decidir com o dono se o mural ganha arrastar/giroscopio, e os outros formatos (quebra-cabeca, selo, ingresso).

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Visual 2,5D (sombra, inclinacao) so no aparelho.
- Muitas pecas: a grade do mural nao tem paginacao; testar com dezenas de pecas.
- Build/TestFlight: so com ordem do dono.
