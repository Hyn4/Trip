# Backlog — Trip (v1)

## Concluído na v1
- [x] Criar `TripConfig` com `BuilderCodec` e `JavaPlugin.withConfig` para leitura/geração automática de `config.json`.
- [x] Criar `TripComponent` (estado por jogador, multiplayer-safe).
- [x] Criar `PlayerJoinSystem` para garantir `TripComponent` em todo jogador conectado.
- [x] Criar `PlayerTripEvent` cancelável (`IEvent<Void>`, `ICancellable`).
- [x] Implementar `TripPhysicsMath` (classificação de superfícies, multiplicadores, probabilidade invariante a `dt` e decaimento exponencial).
- [x] Implementar `WorldSurfaceHelper` (lookup do bloco sob o jogador e detecção de parede sólida à frente).
- [x] Implementar `TripFeedbackHelper` (câmera abaixada, `CameraShakeEffect`, reset via `CameraManager`, partículas e som contextuais via `BlockParticleSet`/`BlockSoundSet` e overrides opcionais).
- [x] Implementar `TripSystem` em `GatherDamageGroup` com `isParallel() == false`.
- [x] Implementar comandos `/trip now`, `/trip toggle` e `/trip status`.
- [x] Criar testes unitários (JUnit 5) para `TripPhysicsMath` e `TripConfig`.

## Próximos Passos / Pós-v1
- [ ] Testar e calibrar valores de sensação (câmera, `MomentumMultiplier`, `SlideFrictionPerSecond`, `ScrapeDamage` e `WallImpactDamage`) no `devserver`.
- [ ] Avaliar adição de animação customizada (`.blockyanim`) de queda/levantar.
- [ ] Avaliar som customizado (`.ogg`) caso os sons nativos do `BlockSoundSet` pareçam sutis demais.
