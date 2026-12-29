# Decisões de Arquitetura e Design (ADRs)

Este arquivo registra as decisões de arquitetura e design tomadas durante o desenvolvimento do **Trip**.

## Formato para Novas Decisões

```markdown
## [ADR-XXXX] Título curto da decisão
- **Data:** YYYY-MM-DD
- **Status:** Proposta | Aceita | Substituída
- **Contexto:** Qual problema ou necessidade motivou a decisão.
- **Decisão:** O que foi decidido fazer e como se encaixa na arquitetura do mod.
- **Classes / Arquivos afetados:** Lista de arquivos ou pacotes relacionados.
- **Consequências:** Impactos positivos, trade-offs ou restrições decorrentes.
```

---

## Registro de Decisões

## [ADR-0001] Estado por Jogador em Componentes ECS (Multiplayer-Safe)
- **Data:** 2026-12-29
- **Status:** Aceita
- **Contexto:** Em mods Hytale baseados em ECS, sistemas (`EntityTickingSystem`) são singletons compartilhados entre todas as entidades do mundo. Armazenar timers ou estado de sessão em campos do sistema quebra em multiplayer.
- **Decisão:** Todo estado de tropeço (se está caído, tempo restante, cooldown, velocidade capturada, flag de toggle) será armazenado exclusivamente em `TripComponent` anexado à entidade do jogador.
- **Classes / Arquivos afetados:** `components/TripComponent.java`, `systems/`.
- **Consequências:** Garante funcionamento seguro em servidores multiplayer e compatibilidade limpa com outros mods.

## [ADR-0002] Gatilho Exclusivo em Sprint com Modificadores de Superfície
- **Data:** 2026-12-29
- **Status:** Aceita
- **Contexto:** O tropeço deve ser uma surpresa engraçada e justa sem punir movimentação casual.
- **Decisão:** O sorteio de tropeço ocorre apenas quando o jogador está correndo (`sprint`) no chão e fora do cooldown mínimo (~30s), com chance base rara (~1%–2%/s) multiplicada por regras simples de superfície (gelo, lama, neve, descida de desníveis).
- **Classes / Arquivos afetados:** `systems/TripChanceSystem.java`, `config/TripConfig.java`, `utils/SurfaceModifier.java`.
- **Consequências:** Cria risco/recompensa natural ao correr e dá identidade ambiental ao tropeço já na v1.

## [ADR-0003] Física de Embalo, Dano Leve e Incapacitação Curta
- **Data:** 2026-12-29
- **Status:** Aceita
- **Contexto:** A queda precisa ter peso físico e consequência real sem frustrar o jogador.
- **Decisão:** Ao tropeçar, o jogador mantém o vetor de velocidade horizontal da corrida com desaceleração natural no chão, sofre dano leve de queda/ralado (com dano adicional ao colidir com parede em alta velocidade) e fica incapacitado por timer fixo curto (~1,5s–2,0s), travando movimentação e pulo mas mantendo controle da câmera.
- **Classes / Arquivos afetados:** `systems/TripStateSystem.java`, `handlers/TripStartHandler.java`, `handlers/TripEndHandler.java`.
- **Consequências:** Preserva a comédia e o perigo situacional (beiradas, paredes, mobs) mantendo o tempo morto curto.

## [ADR-0004] Feedback com Assets Nativos na v1 + Arquitetura Aberta para Modpacks
- **Data:** 2026-12-29
- **Status:** Aceita
- **Contexto:** O mod foi pensado para rodar em conjunto com outros mods e ser iterado rapidamente.
- **Decisão:** Utilizar assets nativos do Hytale na v1 (câmera abaixada, `CameraShakeEffect`, partículas de poeira/terra e som nativo de queda), expondo um arquivo `config.json`, comandos `/trip` (`now`, `toggle`, `status`) e um evento `PlayerTripEvent` cancelável.
- **Classes / Arquivos afetados:** `config/TripConfig.java`, `events/PlayerTripEvent.java`, `commands/`.
- **Consequências:** Entrega rápida de um MVP polido, fácil de balancear em modpacks e extensível por outros mods ou animações customizadas futuras.

## [ADR-0005] Config Nativa (`withConfig`), Feedback Contextual por Bloco e Segurança de Thread ECS
- **Data:** 2026-12-29
- **Status:** Aceita
- **Contexto:** Durante a inspeção do `Server-0.9.0-pre.2-sources.jar`, foram identificadas APIs nativas e restrições de concorrência importantes do Hytale.
- **Decisão:**
  1. Usar `PluginBase.withConfig("config", TripConfig.CODEC)` no construtor de `TripMod` (obrigatório antes de `setup()`), salvando `config.json` padrão em `start()` se ainda não existir.
  2. Derivar partículas e sons diretamente do `BlockParticleSet` e `BlockSoundSet` do bloco sob o jogador (`HardLand`/`SoftLand`/`Sprint` e `Land`/`Hit`), mantendo overrides opcionais (`CustomSoundEventId`, `CustomParticleSystemId`, `CustomAnimationId`) no `config.json`.
  3. Usar `Velocity.getClientVelocity()` (com fallback para delta de posição e direção de `HeadRotation` para `/trip now` parado) e `addInstruction(..., ChangeVelocityType.Set)` para preservar o embalo client-authoritative.
  4. Executar `TripSystem` em `DamageModule.get().getGatherDamageGroup()` (exigido para `DamageSystems.executeDamage`) e com `isParallel() == false` (exigido para consultas a chunks sem deadlock).
  5. Resetar a câmera via `CameraManager.resetCamera(playerRef)` para não bloquear a alternância de terceira pessoa (F5).
- **Classes / Arquivos afetados:** `TripMod.java`, `config/TripConfig.java`, `systems/TripSystem.java`, `utils/WorldSurfaceHelper.java`, `utils/TripFeedbackHelper.java`.
- **Consequências:** Menor acoplamento com nomes fixos de assets, feedback visual/sonoro que se adapta automaticamente a qualquer bloco (inclusive de outros mods) e conformidade com as invariantes do ECS do Hytale.
