# HANDOFF — 2026-12-01 — Carrossel da Colecao (referencia em video)

## Goal
Chegar perto do video de referencia do dono (itens 3D recortados em carrossel horizontal). Aprovado 2026-12-01 pelo dono: viabilidade primeiro, depois "Interface primeiro" = modo Carrossel NOVO dentro da Colecao, ao lado da grade 2x2 (toggle por icone, preferencia por aparelho). Plano aprovado: regras com testes primeiro, tela nas duas plataformas, branch recomeçada do main.

## State (verified, with evidence)
- Main `96c21e4`: fatias 5-6 + miniatura de pasta mergeadas pelo dono. Release run 46279983286 (main): iOS enviado ao TestFlight, APK release assinado gerado (tentativa 2, apos 429 do Maven Central).
- Carrossel: implementado na branch `claude/suuvi-ui-ux-round-3-78cvui` (recomeçada de main). Aguardando CI. Sem prova visual.
- Merge: nenhum PR aberto. Production/TestFlight: build anterior (sem o carrossel).

## Decisions (and why)
- Carrossel gira o RECORTE (rotationY / rotation3DEffect), nao o modelo 3D: barato e sem malha por item. Nao e escaneamento fotografico.
- Viabilidade do 3D fotografico: iOS possivel via Object Capture (verificar `PhotogrammetrySession.isSupported`); Android sem opcao embutida/aberta achada (so servidor). Nao implementado.
- Sem texto, imagem ou moldura tracejada do video no app (regra AGENTS.md §4).

## Files touched
- fixtures/carousel.json + CarouselFixtureTest.kt + CarouselFixtureTests.swift — scale, opacity, yaw, progress, viewMode
- android: domain/CarouselRules.kt, ui/components/PieceCarousel.kt, CollectionScreen.kt (toggle + menu extraido), SettingsScreen.kt (Prefs.collectionMode), strings, ic_gallery_horizontal
- ios: Domain/CarouselRules.swift, Components/PieceCarousel.swift, Screens/CollectionView.swift, Localizable.strings, icone
- design/icons/gallery-horizontal.svg (Lucide, ISC) + saidas geradas

## Next step (exact, first action)
Ler o CI do commit do carrossel (`gh api repos/lucasouzadev/suuvi/commits/<sha>/check-runs`); se falhar, corrigir na mesma branch (max 2 tentativas por causa).

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Giro, escala, snap do pager e sentido do giro (sinal de rotationY) so provaveis no aparelho.
- Abas "inventory/collections" e Shelf no estilo do video: fora do escopo, aguardam decisao.
- 3D fotografico (Object Capture no iOS) aguarda decisao; Android exigiria servidor (conflita com "sem backend").
- Privacidade (App Store Connect / Play Console): dono disse que fez; nao verificado por mim.
