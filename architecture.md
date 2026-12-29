# Arquitetura do Projeto — Trip

## Configuração e Build
- **Build System:** Gradle (`build.gradle.kts`, `settings.gradle.kts`)
- **Java:** 27 (toolchain Gradle)
- **Plugin Hytale:** `dev.scaffoldit` (`0.2.+`), patchline `pre-release`, versão `latest` (resolvido como `0.9.0-pre.2`)
- **Manifest:**
  - `Group`: `Hyn4`
  - `Name`: `Trip`
  - `Main`: `com.hyn4.trip.TripMod`

## Estrutura de Pacotes (`src/main/java/com/hyn4/trip/`)

| Pacote | Papel | Classes |
| --- | --- | --- |
| `com.hyn4.trip` | Ponto de entrada do mod | `TripMod` |
| `config` | Configuração nativa via `BuilderCodec` e `JavaPlugin.withConfig` | `TripConfig` |
| `components` | Componentes ECS por jogador (multiplayer-safe) | `TripComponent` |
| `events` | Eventos públicos canceláveis para integração com outros mods | `PlayerTripEvent` |
| `systems` | Sistemas ECS de ciclo de vida e ticking | `PlayerJoinSystem`, `TripSystem` |
| `commands` | Comandos `/trip` (`now`, `toggle`, `status`) | `TripCommand`, `TripNowCommand`, `TripToggleCommand`, `TripStatusCommand` |
| `utils` | Matemática pura, lookup de blocos e feedback nativo | `TripPhysicsMath`, `WorldSurfaceHelper`, `TripFeedbackHelper` |

## Testes (`src/test/java/com/hyn4/trip/`)
- `utils/TripPhysicsMathTest.java` — Classificação de superfícies, multiplicadores, invariância temporal de probabilidade e decaimento de velocidade.
- `config/TripConfigTest.java` — Valores padrão e sanitização de parâmetros.

## Recursos (`src/main/resources/`)
- `manifest.json`
- Feedback audiovisual na v1 usa `BlockParticleSet` e `BlockSoundSet` nativos dos blocos do Hytale, com suporte a overrides opcionais no `config.json`.
