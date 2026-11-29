# OWNER_DECISIONS — suuvi

Dated log of the owner's standing instructions (format and rules: `docs/agents/standard/OWNER-DECISIONS-TEMPLATE.md`).
Newest first. Never delete: mark `SUPERSEDED by <date>`. The current one-line rule lives in `AGENTS.md`.

## 2026-11-29
- [stated] Fatia 6: botao "usar localizacao atual" na Edicao de peca (so a peca, nao a pasta) preenche o @lugar com o nome do geocoder do sistema e guarda lat/lon. Dono escolheu o nome do sistema ciente de que o geocoder consulta a rede da Apple/Google; isso abre excecao a "nada sai do aparelho" so quando ele toca no botao. Sem busca online propria, sem chave. O texto "Tudo fica neste aparelho." em Configuracoes ainda nao reflete a excecao (pendente de decisao).

## 2026-11-27
- [stated] Lógica duplicada em Swift e Kotlin; sem KMP e sem React Native.
- [stated] App 3D local (suuvi lite): sem backend, sem IA paga; 3D gerado por código (pin, ímã, moeda).
- [stated] Componentes visuais iguais às referências; sheets, menus e compartilhamento nativos.

## 2026-11-27 (UI)
- [stated] Telas principais primeiro: Shelf, Pastas, Busca, Colecao, Edicao, Configuracoes; camera/3D depois. Notas em docs/ui-reference.md.
- [stated] Segmentos da Shelf: Colecao / Recebidas. Formato padrao da peca: moeda. Recap fora da v1.1.
- [stated] Configuracoes: lista nativa agrupada.

- 2026-11-27: emojis padronizados com Fluent Emoji Flat (MIT) nas duas plataformas; seletor da v1 usa lista curada (~150), nao o conjunto completo.
