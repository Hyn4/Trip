# One-Page Design — Trip

## 1. Pitch
Um mod pequeno, modular e compatível com modpacks para Hytale: enquanto o jogador **corre (sprint)** no chão, há uma pequena chance imprevisível de **tropeçar e cair**, carregando o embalo da corrida, sofrendo dano leve de ralado/impacto e ficando brevemente incapacitado até se levantar.

---

## 2. Pilares de Design
1. **Leve e componível:** Escopo enxuto, configurável via `config.json` e com evento cancelável (`PlayerTripEvent`) para integração limpa com outros mods.
2. **Risco natural ao correr:** Andar normalmente nunca faz tropeçar — apenas correr (sprint) no chão, com modificadores simples por tipo de superfície (gelo, lama, neve, degraus/desníveis).
3. **Física com embalo e impacto:** A queda preserva a velocidade horizontal da corrida com desaceleração natural no chão, aplicando dano leve de ralado ou impacto em parede em alta velocidade.
4. **Incapacitação curta e clara:** Timer fixo curto (~1,5s a 2,0s) travando movimentação e pulo (câmera livre), com feedback sensorial imediato via assets nativos do Hytale.
5. **Multiplayer-safe:** Todo estado de tropeço vive em componentes ECS por jogador, nunca em campos compartilhados de Systems.

---

## 3. Especificação da v1

| Aspecto | Decisão |
| --- | --- |
| **Condição de gatilho** | Apenas correndo (`sprint`) no chão (andar normalmente nunca dispara). |
| **Frequência base** | Rara/imprevisível: ~1% a 2% por segundo correndo, com cooldown mínimo de ~30s entre tropeços. |
| **Modificadores de superfície** | Multiplicadores simples por bloco/terreno sob o jogador (ex.: gelo, lama, neve) e descida de degraus/desníveis. |
| **Física e dano** | Carrega o embalo horizontal da corrida com desaceleração natural; aplica dano leve de queda/ralado (e impacto extra ao colidir com parede em alta velocidade). |
| **Incapacitação e recuperação** | Timer fixo de ~1,5s a 2,0s; trava movimentação e pulo, mantém câmera livre; levanta automaticamente ao expirar. |
| **Feedback audiovisual (v1)** | Assets nativos do Hytale: câmera abaixada + *camera shake* no impacto + partículas de poeira/terra + som nativo de queda. Estrutura pronta para animação customizada (`.blockyanim`) no futuro. |
| **Configuração e Debug** | Arquivo `config.json` (chance, cooldown, multiplicadores de superfície, duração, dano) + comandos `/trip now`, `/trip toggle`, `/trip status`. |
| **Integração com outros mods** | Evento `PlayerTripEvent` cancelável disparado antes da queda, permitindo que outros mods bloqueiem ou reajam ao tropeço. |

---

## 4. Fluxo da Mecânica
```text
[Jogador correndo (sprint) no chão + fora de cooldown]
        │
        ▼ (sorteio por tick: chance base × modificador de superfície)
[Dispara PlayerTripEvent (cancelável)]
        │ (se não cancelado)
        ▼
[Entra em estado TRIPPED no TripComponent]
        ├──► Captura velocidade horizontal e aplica embalo/deslize
        ├──► Aplica dano leve de ralado (e verifica colisão lateral com parede)
        ├──► Trava movimentação/pulo via MovementManager (câmera livre)
        ├──► Feedback: câmera abaixada + CameraShake + partículas + som nativo
        ▼
[Timer (~1.5s–2.0s) expira]
        │
        ▼
[Restaura MovementManager, câmera padrão e inicia cooldown (~30s)]
```
