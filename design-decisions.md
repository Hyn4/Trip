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
- **Decisão:** Todo estado de tropeço (se está caído, tempo restante, cooldown, velocidade capturada) será armazenado exclusivamente em componentes ECS anexados à entidade do jogador.
- **Classes / Arquivos afetados:** `components/`, `systems/`.
- **Consequências:** Garante funcionamento seguro em servidores multiplayer e compatibilidade limpa com outros mods.
