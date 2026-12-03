# HANDOFF — 2026-12-03 — Rodada de correções: tipos de objeto (molde) + polimento 3D

## Goal
Corrigir os defeitos levantados (build do iPhone saiu dos PRs mais recentes) e polir os modelos 3D para "construir os elementos melhores com as dimensões que temos". Pedido do dono em 2026-12-03; enquanto ele dormia: seguir só com o que é seguro e reversível, sem merge na main, sem fechar/apagar PRs ou branches, nada com custo.

## State (verified, with evidence)
- Branch `claude/suuvi-fix-round`, criada de `claude/suuvi-polaroid-format` (PR #9, `33a4127`) porque as capturas do dono mostram o seletor Recorte/Polaroid, que só existe no PR #9.
- Push: BLOCKED nesta sessão (API do GitHub e add_repo negados). Commit local + `git bundle` e patches entregues fora do repo. Ninguém abriu PR.
- QA automatizado: testes de domínio Kotlin rodados num harness JVM próprio (domain + data, fora do Gradle do Android): PASS 80 testes, 0 falhas, incluindo `KindFixtureTest` (fixtures/kind.json). Build Android, build iOS, `KindFixtureTests.swift`, `SavedPieceFormatTests` (kind) e Robolectric: NOT RUN (sem SDK Android/Xcode aqui). CI é a primeira prova de compilação.
- QA físico: pendente (capturar moeda, carta, Polaroid, quebra-cabeça, cubo com 6 fotos, pedra frente+verso).
- Renders 3D antes/depois (rasterizador próprio sobre as malhas do harness): antes, moeda/quebra-cabeça/pedra usavam a foto do verso como parede lateral e carta/cubo caíam numa moeda de reserva; depois, todos com o sólido e as faces certas.

## Decisions (and why)
- Raiz dos defeitos: 4 faces fixas para todo objeto. Agora cada peça tem um TIPO (KindRules, iOS e Android, fixtures/kind.json): objeto (frente, verso, 2 lados), moeda/carta/quebra-cabeça (frente, verso), cubo (6). Polaroid = carta com a moldura só na frente (opção do seletor, não um tipo).
- Sólido pelo tipo (SolidPlanner): moeda = elipse, carta/cubo = retângulo de cantos redondos, objeto/quebra-cabeça = silhueta; espessura em milésimos da frente; cada face vira textura no seu plano (verso, lados, topo, base).
- Foto sem recorte vale para moeda, carta e cubo (o objeto enche a foto). Se o sólido não sai, a Captura avisa e o visualizador mostra aviso, em vez da moeda de reserva que escondia a falha.
- Peça guarda o tipo: SavedPiece.kind (Room v9, MIGRATION_8_9; SwiftData opcional). null = peça antiga (frente, lados, verso).
- Configurações: "Formato padrão" (Moeda/Pin/Ímã, sem efeito) virou "Tipo padrão" (abre a Captura). Perfil da coleção: linha fixa "Formato: Moeda" removida. Lista: nome da coleção no lugar só do @lugar e da letra do formato. Busca iOS: campo dentro da folha (a barra do sistema ficava cortada). iOS travado no modo claro (cores fixas claras quebravam no escuro).

## Files touched
- fixtures/kind.json; Domain KindRules (novo), SolidRules (SolidPlanner/FaceMask), ShapeRules.frame, ViewerRules.topPlane/region(ny), FaceRules/CaptureRules (max) — Kotlin e Swift; testes KindFixtureTest.kt, KindFixtureTests.swift, SavedPieceFormatTest(s) (kind)
- ShapeLoader (Kotlin e Swift): sólido pelo tipo, peles por região
- Android: CaptureScreen, KindPicker (novo), ViewerScreen, EditScreen, SettingsScreen (Prefs.defaultKind), MainActivity, CollectionScreen, CollectionProfileSheet, ShelfRow, FacesStrip, Entities/SuuviDatabase/SuuviDb, strings en + pt-BR
- iOS: CaptureView, KindPicker (novo), ViewerView, EditView, SettingsView, SearchView, SuuviApp, CollectionView, CollectionProfileView, ShelfRow, FacesStrip, Models, Localizable en + pt-BR, project.yml (modo claro)

## Next step (exact, first action)
Empurrar `claude/suuvi-fix-round` (ou aplicar o bundle) e abrir PR contra a base escolhida pelo dono; ler o CI e corrigir erros de compilação na mesma branch.

## Risks / blocked / owner decisions needed
- Código de UI nunca compilado (só checagem de sintaxe Kotlin); pode haver erro de tipo que só o CI mostra.
- Dono decide: base do PR (PR #9 ou main) e merge; se SettingsRules.tiers (sem uso agora) sai do fixture.
- Visual no aparelho: proporções da carta/moeda, cubo com 6 fotos, legibilidade dos rótulos das vagas.

## Fix rounds only
Defect class: modelo único para objetos diferentes · recorrência: sim (Polaroid com 4 vagas, cubo virando moeda) · módulo: Domain/KindRules + SolidPlanner · guarda: fixtures/kind.json nos dois lados · ledger: este arquivo.
