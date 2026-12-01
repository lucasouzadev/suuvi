# HANDOFF — 2026-12-01 — Formato Polaroid + mural 2,5D (direcao nova do dono)

## Goal
Em vez de escanear objetos reais em 3D (fotogrametria descartada), o app oferece FORMATOS definidos (Moeda, Pin, Ima ja existem so como rotulo; agora Polaroid, depois quebra-cabeca, selo, ingresso) e um MURAL de memorias (parede 2,5D) para ver a colecao. Aprovado 2026-12-01 pelo dono: Polaroid primeiro; mural 2,5D; fatia 1 = formato Polaroid. Build/TestFlight e merge so por ordem explicita.

## State (verified, with evidence)
- Main `2d61e80`: carrossel da Colecao mergeado (PR #7). Release de TestFlight com o carrossel: NAO feito.
- Branch `claude/suuvi-polaroid-format` (nova, de main; push permitido pelo dono): fatia 1a implementada, aguardando CI. Nunca compilada localmente (sem SDK).
- PR #8 (teste de fotogrametria, branch `claude/suuvi-ui-ux-round-3-78cvui`): parado em rascunho, CI verde em `4e8fea9`, NAO mergear. Motivo: ObjectCaptureSession/View nao existem no SDK de aparelho do Xcode 26.6; a versao por fotos (PhotogrammetrySession) compila mas nunca rodou num iPhone.
- Release de TestFlight de `4e8fea9` foi cancelado por infra (sem passos); sem build novo desde `96c21e4`.

## Decisions (and why)
- Formato = "compositor de imagem": cada formato gera um PNG com alfa (Polaroid = cartao de papel, foto quadrada, base larga) e o pipeline de recorte/contorno/extrusao atual faz o 3D. Nao mexe no visualizador.
- Medidas da Polaroid em inteiros, fixture `fixtures/format.json` (mesmas no iOS e Android). Proporcao 57/297/20 por mil do lado.
- Hoje o formato era so rotulo: a peca salva NAO guarda formato. Persistir (Room v8 + SwiftData) fica para a fatia 1b.

## Files touched (fatia 1a)
- fixtures/format.json + FormatFixtureTest.kt + FormatFixtureTests.swift; Domain/FormatRules (Kotlin e Swift)
- services/PolaroidComposer (Kotlin e Swift); CaptureScreen.kt / CaptureView.swift (seletor Recorte | Polaroid, compositor no lugar do recorte); strings en + pt-BR

## Next step (exact, first action)
Ler o CI do PR em rascunho da fatia 1a; se falhar, corrigir na mesma branch (max 2 tentativas por causa). Depois 1b: guardar o formato na peca (SavedPiece.format, Room v8, SwiftData opcional) e passar o formato da Captura ate a Edicao.

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Visual da Polaroid (proporcoes, cor do papel, sombra) so no aparelho.
- Mural 2,5D, quebra-cabeca e outros formatos: ainda nao iniciados.
- Apple: certificados de desenvolvimento chegaram ao limite uma vez (dono revogou); build de TestFlight depende disso e do runner macOS.
