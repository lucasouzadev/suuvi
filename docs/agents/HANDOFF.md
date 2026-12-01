# HANDOFF — 2026-12-01 — Carrossel da Colecao (referencia em video)

## Goal
Chegar perto do video de referencia do dono (itens 3D recortados em carrossel horizontal). Aprovado 2026-12-01 pelo dono: viabilidade primeiro, depois "Interface primeiro" = modo Carrossel NOVO dentro da Colecao, ao lado da grade 2x2 (toggle por icone, preferencia por aparelho). Plano aprovado: regras com testes primeiro, tela nas duas plataformas, branch recomeçada do main.

## State (verified, with evidence)
- Main `96c21e4`: fatias 5-6 + miniatura de pasta mergeadas pelo dono. Release run 46279983286 (main): iOS enviado ao TestFlight, APK release assinado gerado (tentativa 2, apos 429 do Maven Central).
- Carrossel: CI PASS no commit `80701f4` (run 46578851160): tokens+fixtures, ios (simulador), android (testes+apk), android (emulador) — todos SUCCESS. Branch recomeçada de main. Sem prova visual (giro, escala, deslize so no aparelho).
- PR #7 (rascunho, marcado pronto para revisao pelo dono em 2026-12-01): aberto, nao mergeado, mergeable_state clean.
- Merge: PR #7 aberto, nao mergeado (so com ordem do dono). TestFlight/APK: build anterior (96c21e4), sem o carrossel. Novo build so com ordem do dono.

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
Aguardar ordem do dono: (a) merge do PR #7, (b) build de TestFlight/APK com o carrossel, (c) testes fisicos da fatia 5-6 e do carrossel. Sem codigo novo sem ordem.

## Risks / blocked / owner decisions needed
- Sem SDK local: CI e a unica prova de compilacao. Giro, escala, snap do pager e sentido do giro (sinal de rotationY) so provaveis no aparelho.
- Abas "inventory/collections" e Shelf no estilo do video: fora do escopo, aguardam decisao.
- 3D fotografico (Object Capture no iOS) aguarda decisao; Android exigiria servidor (conflita com "sem backend").
- Privacidade (App Store Connect / Play Console): dono disse que fez; nao verificado por mim.
