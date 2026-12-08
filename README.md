# suuvi

[![ci](https://github.com/lucasouzadev/suuvi/actions/workflows/ci.yml/badge.svg)](https://github.com/lucasouzadev/suuvi/actions/workflows/ci.yml)
[![Licença: MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue.svg)](LICENSE)
![SwiftUI](https://img.shields.io/badge/iOS-SwiftUI-0a84ff)
![Jetpack Compose](https://img.shields.io/badge/Android-Jetpack%20Compose-3ddc84)

**Seus suvenires, em 3D, numa estante.** O suuvi é um app de coleções: você fotografa um objeto (uma moeda, uma pedra, um cubo mágico, uma Polaroid), o app recorta o objeto da foto e o transforma num sólido 3D que você gira com o dedo e guarda em pastas. Tudo fica no aparelho, sem conta e sem servidor.

> **In English:** suuvi is a native collections app. Photograph an object, the app cuts it out of the photo (Apple Vision on iOS, ML Kit subject segmentation on Android) and builds a 3D solid from its outline that you can spin, pinch and keep in folders on a shelf. Two fully native apps (SwiftUI and Jetpack Compose) whose business rules are duplicated on purpose and kept in lockstep by shared JSON fixtures that both test suites must pass. No backend, no paid AI, no API keys: everything stays on the device.

| Estante | Coleção | Peça em 3D | Busca |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/shelf.png" width="170" alt="Estante com o cartão do dia e a lista de peças"> | <img src="docs/screenshots/colecao.png" width="170" alt="Coleção com peças em cartões levemente inclinados"> | <img src="docs/screenshots/viewer.png" width="170" alt="Peça em forma de coração recortada e extrudada em 3D"> | <img src="docs/screenshots/busca.png" width="170" alt="Busca de peças com filtros"> |

<sub>Capturas do simulador de iOS gerado no CI, com peças de exemplo; o recorte por foto só funciona em aparelho de verdade.</sub>

## O que o app faz

- **Captura:** tire até quatro fotos de um objeto; o recorte do fundo roda no aparelho (iOS 17+ com Vision; Android 8+ com ML Kit).
- **Peça 3D:** o contorno recortado vira um sólido (prisma com chanfro) que gira e dá zoom. Não é escaneamento fotográfico: a malha é gerada por código a partir da silhueta.
- **Estante, pastas e coleções:** a peça ganha nome, lugar, número e emoji, e entra numa coleção em grade 2×2 ou em carrossel.
- **Busca e filtros** por nome, lugar e tipo.
- **Lugar atual** (opcional) preenchido pelo geocoder do sistema.
- **Configurações** em lista nativa; idioma segue o sistema (inglês e português do Brasil).

## Destaques técnicos

- **Dois apps nativos, uma só regra:** a lógica (numeração, contorno, malha, coleção, busca…) existe em Swift e em Kotlin, e cada regra só vale quando os mesmos arquivos de [`fixtures/`](fixtures/) passam nas duas plataformas.
- **Tokens como fonte única:** cores e espaços saem de `design/tokens.json` para Swift e Kotlin por script; o CI recusa tokens ou ícones gerados fora de dia e confere o contraste WCAG AA.
- **Malha 3D própria:** triangulação do contorno por ear clipping e extrusão com chanfro, nos dois idiomas, com fixtures de malha.
- **Privacidade por construção:** sem backend, sem chave de API, sem IA paga; nada sai do aparelho.
- **CI completo:** tokens e fixtures, testes e build no simulador do iOS, testes unitários, APK e emulador no Android, com capturas de tela nos artefatos.
- **Release manual e assinado:** o workflow `release` gera o APK assinado e envia o build do iOS para o TestFlight.

## Como rodar

Não precisa de nada além dos SDKs de cada plataforma.

```bash
# gerar tokens e ícones (Python 3)
python3 scripts/gen_tokens.py && python3 scripts/gen_icons.py

# iOS (Xcode 16+ e XcodeGen)
xcodegen generate -s ios/project.yml
xcodebuild -scheme Suuvi -destination 'platform=iOS Simulator,name=iPhone 16' test

# Android (JDK 17 e Android SDK)
cd android && ./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## Estrutura

```text
suuvi/
├── ios/        app SwiftUI (Screens, Components, Domain, Services, Data, Design)
├── android/    app Jetpack Compose (ui, domain, services, data, design)
├── fixtures/   casos de teste compartilhados pelas duas plataformas
├── design/     tokens, ícones e emojis (fonte única)
├── scripts/    geradores de tokens, ícones e emojis; checagem de contraste
└── docs/       notas de UI, hápticos e regras para agentes
```

A especificação viva do produto está [neste documento](https://claude.ai/artifact/5axErpX3kDogFpV1yC5THA); o [`SPEC.md`](SPEC.md) aponta para ela até a versão aprovada ser exportada.

## Status e roadmap

Protótipo funcional (v0.1.0), em testes por TestFlight e APK assinado; ainda não está nas lojas. O que está pronto na `main`: captura com recorte, peça 3D, estante, pastas, busca, coleção em grade e em carrossel, edição e configurações.

- [ ] Tipos de objeto com faces e sólido próprios (Polaroid, quebra-cabeça): pronto no branch `claude/suuvi-fix-round`, ainda não integrado.
- [ ] Mural de memórias: pronto no branch `claude/suuvi-mural`, ainda não integrado.
- [ ] Validar em aparelho o recorte, o giro e o carrossel (o CI só prova que compila e que as regras passam).
- [ ] Decidir se o 3D passa a vir de escaneamento fotográfico (no iOS, Object Capture; no Android não há opção embutida, e um servidor conflita com "sem backend").
- [ ] Revisar o escopo e a arquitetura da v1 e fechar a spec em `SPEC.md`.

## Créditos

Emojis: [Fluent Emoji Flat](https://github.com/microsoft/fluentui-emoji) (MIT). Ícones: [Lucide](https://lucide.dev) (ISC). Feito com o fluxo de trabalho do [agent-kit](https://github.com/lucasouzadev/agent-kit-skill); as regras para agentes estão em [`AGENTS.md`](AGENTS.md).

## Licença

[MIT](LICENSE) © 2026 Lucas Souza.
