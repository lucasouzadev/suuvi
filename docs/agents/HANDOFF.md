# HANDOFF — 2026-12-03 — Rodada de correções: tipos de objeto (molde) + polimento 3D

## Goal
Corrigir os defeitos levantados (build do iPhone saiu dos PRs mais recentes) e polir os modelos 3D para "construir os elementos melhores com as dimensões que temos". Pedido do dono em 2026-12-03; enquanto ele dormia: seguir só com o que é seguro e reversível, sem merge na main, sem fechar/apagar PRs ou branches, nada com custo.

## State (verified, with evidence)
- Branch `claude/suuvi-fix-round`, criada de `claude/suuvi-polaroid-format` (PR #9, `33a4127`) porque as capturas do dono mostram o seletor Recorte/Polaroid, que só existe no PR #9.
- PR #11 (rascunho, sem merge) sobre o PR #9. CI do commit eb98deb: tokens+fixtures PASS, android (testes + apk) PASS; iOS e emulador: ver o PR.
- Commit seguinte: Polaroid e quebra-cabeça com 1 foto e verso gerado (pedido do Juice, 2026-12-03 09:00 UTC).
- QA automatizado: testes de domínio Kotlin rodados num harness JVM próprio (domain + data, fora do Gradle do Android): PASS 81 testes, 0 falhas, incluindo `KindFixtureTest` (fixtures/kind.json). Build Android, build iOS, `KindFixtureTests.swift`, `SavedPieceFormatTests` (kind) e Robolectric: NOT RUN (sem SDK Android/Xcode aqui). CI é a primeira prova de compilação.
- QA físico: pendente (capturar moeda, carta, Polaroid, quebra-cabeça, cubo com 6 fotos, pedra frente+verso).
- Renders 3D antes/depois (rasterizador próprio sobre as malhas do harness): antes, moeda/quebra-cabeça/pedra usavam a foto do verso como parede lateral e carta/cubo caíam numa moeda de reserva; depois, todos com o sólido e as faces certas.

## Decisions (and why)
- Raiz dos defeitos: 4 faces fixas para todo objeto. Agora cada peça tem um TIPO (KindRules, iOS e Android, fixtures/kind.json): objeto (frente, verso, 2 lados), moeda/carta (frente, verso), cubo (6), Polaroid e quebra-cabeça montado (só a frente).
- Polaroid e quebra-cabeça (Juice, 2026-12-03): conteúdo de uma face só; o verso é gerado, fundo escuro (token text) com ícone claro (token canvas): câmera na Polaroid, peça no quebra-cabeça (KindRules.backMark/backSize/markShapes, SolidPlan.back). Polaroid virou tipo próprio (antes carta + formato); a moldura continua só na frente. Quebra-cabeça montado = retângulo fino (15‰) que aceita foto sem recorte.
- Sólido pelo tipo (SolidPlanner): moeda = elipse, carta/Polaroid/quebra-cabeça/cubo = retângulo de cantos redondos, objeto = silhueta; espessura em milésimos da frente; cada face vira textura no seu plano (verso, lados, topo, base).
- Foto sem recorte vale para moeda, carta e cubo (o objeto enche a foto). Se o sólido não sai, a Captura avisa e o visualizador mostra aviso, em vez da moeda de reserva que escondia a falha.
- Peça guarda o tipo: SavedPiece.kind (Room v9, MIGRATION_8_9; SwiftData opcional). null = peça antiga (frente, lados, verso).
- Configurações: "Formato padrão" (Moeda/Pin/Ímã, sem efeito) virou "Tipo padrão" (abre a Captura). Perfil da coleção: linha fixa "Formato: Moeda" removida. Lista: nome da coleção no lugar só do @lugar e da letra do formato. Busca iOS: campo dentro da folha (a barra do sistema ficava cortada). iOS travado no modo claro (cores fixas claras quebravam no escuro).

## Files touched
- fixtures/kind.json; Domain KindRules (novo), SolidRules (SolidPlanner/FaceMask), ShapeRules.frame, ViewerRules.topPlane/region(ny), FaceRules/CaptureRules (max) — Kotlin e Swift; testes KindFixtureTest.kt, KindFixtureTests.swift, SavedPieceFormatTest(s) (kind)
- ShapeLoader (Kotlin e Swift): sólido pelo tipo, peles por região
- Android: CaptureScreen, KindPicker (novo), ViewerScreen, EditScreen, SettingsScreen (Prefs.defaultKind), MainActivity, CollectionScreen, CollectionProfileSheet, ShelfRow, FacesStrip, Entities/SuuviDatabase/SuuviDb, strings en + pt-BR
- iOS: CaptureView, KindPicker (novo), ViewerView, EditView, SettingsView, SearchView, SuuviApp, CollectionView, CollectionProfileView, ShelfRow, FacesStrip, Models, Localizable en + pt-BR, project.yml (modo claro)

## Next step (exact, first action)
Ler o CI do PR #11 (iOS e emulador), corrigir na mesma branch, baixar os artefatos ios-screens/android-screens e conferir as telas. Merge fica com o Juice.

## Risks / blocked / owner decisions needed
- Código de UI nunca compilado (só checagem de sintaxe Kotlin); pode haver erro de tipo que só o CI mostra.
- Dono decide: merge do PR #9 e do #11; se SettingsRules.tiers (sem uso agora) sai do fixture.
- Visual no aparelho: proporções da carta/moeda, cubo com 6 fotos, legibilidade dos rótulos das vagas.

## Fix rounds only
Defect class: modelo único para objetos diferentes · recorrência: sim (Polaroid com 4 vagas, cubo virando moeda) · módulo: Domain/KindRules + SolidPlanner · guarda: fixtures/kind.json nos dois lados · ledger: este arquivo.
