# HANDOFF — 2026-12-01 — Teste de escaneamento 3D (Object Capture, so iOS)

## Goal
Descobrir se da para chegar nos objetos 3D fotograficos do video de referencia do dono. Aprovado 2026-12-01 pelo dono: teste isolado so no iOS, atras de chave, sem mudar o fluxo de criar peca; PR em rascunho. Build/TestFlight so por ordem explicita. Merge so por ordem explicita.

## State (verified, with evidence)
- Main `2d61e80`: carrossel da Colecao (PR #7) mergeado pelo dono (ordem dele) com CI verde no head `1c7a6eb`. Release anterior (APK + TestFlight) foi de `96c21e4`, SEM carrossel.
- Teste 3D: implementado na branch `claude/suuvi-ui-ux-round-3-78cvui` (recomeçada de main), aguardando CI. Nunca rodou: Object Capture precisa de camera real, nao roda no simulador.
- QA: automated pending (compile + ScanRulesTests no CI iOS) · physical pending (iPhone do dono via TestFlight, so com ordem de build).

## Decisions (and why)
- Chave "Teste de escaneamento 3D" em Configuracoes (AppStorage `scan3dTest`, desligada). Ligada, aparece a linha que abre `ScanTestView`.
- `ObjectCaptureSession` (captura guiada) + `PhotogrammetrySession` (processa no aparelho, detalhe `.reduced`) -> USDZ em pasta temporaria; abre com QuickLook; compartilha com ShareLink. Mede tempo, tamanho, fotos e o identificador do aparelho. Nada sai do aparelho.
- `ObjectCaptureSession.isSupported` falso -> mostra aviso e desabilita Iniciar; o fluxo de criar peca nao muda.
- Android: sem opcao embutida/aberta achada; ficaria com servidor (conflita com "sem backend"). Fora do escopo; decisao do dono depois.

## Files touched
- ios/Suuvi/Services/ObjectScanner.swift, Screens/ScanTestView.swift, Domain/ScanRules.swift (+ SuuviTests/ScanRulesTests.swift)
- ios/Suuvi/Screens/SettingsView.swift (chave + linha), SuuviApp.swift (Route.scanTest), Localizable.strings en + pt-BR

## Next step (exact, first action)
Ler o CI do PR em rascunho; se falhar, corrigir na mesma branch (max 2 tentativas por causa). Depois aguardar ordem do dono para build/TestFlight e teste fisico.

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. API de Object Capture so provavel num iPhone com GPU forte; relato de falha nos iPhone 17 Pro com iOS 26.x (post unico, nao confirmado).
- USDZ em `.reduced`: tamanho e qualidade ainda desconhecidos; medidos pelo teste.
- Integrar ao fluxo de criar peca e Android: nao decididos.
