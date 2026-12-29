# Arquitetura do Projeto — Trip

## Configuração e Build
- **Build System:** Gradle (`build.gradle.kts`, `settings.gradle.kts`)
- **Java:** 27 (toolchain Gradle)
- **Plugin Hytale:** `dev.scaffoldit` (`0.2.+`), patchline `pre-release`, versão `latest`
- **Manifest:**
  - `Group`: `Hyn4`
  - `Name`: `Trip`
  - `Main`: `com.hyn4.trip.TripMod`

## Estrutura de Pacotes (`src/main/java/com/hyn4/trip/`)
- `com.hyn4.trip` — Ponto de entrada do mod (`TripMod.java`).
- *(Planejado)* `components` — Componentes ECS por jogador (ex.: `TripComponent` guardando estado caído, timers, cooldown e embalo).
- *(Planejado)* `systems` — Sistemas ECS (`PlayerJoinSystem`, `TripChanceSystem`, `TripStateSystem`).
- *(Planejado)* `events` / `handlers` — Eventos de início e fim de tropeço (permitindo integração com outros mods).
- *(Planejado)* `commands` — Comandos de teste e configuração (`/trip`).

## Recursos (`src/main/resources/`)
- `manifest.json`
- *(Planejado)* `Common/` e `Server/` — Sons, partículas e animações de tropeço/queda.
