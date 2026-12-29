# One-Page Design — Trip

## 1. Pitch
Um mod pequeno e modular para Hytale, feito para ser usado em conjunto com outros mods: aleatoriamente faz o jogador **tropeçar e cair no chão**, ficando incapacitado por um curto período até se levantar. Se o jogador estiver correndo, a velocidade/embalo do movimento é carregada na queda.

---

## 2. Pilares de Design
1. **Leve e componível:** Escopo enxuto, sem conflitar com sistemas pesados de outros mods.
2. **Física com embalo (momentum):** Tropeçar parado ou andando é diferente de tropeçar correndo — a velocidade horizontal é preservada no impulso da queda.
3. **Incapacitação curta e clara:** O jogador fica caído e impedido de agir/andar normalmente por poucos segundos, com feedback visual/sonoro claro até se levantar.
4. **Multiplayer-safe:** Todo estado de tropeço vive em componentes ECS por jogador, nunca em campos compartilhados de Systems.

---

## 3. Fluxo Básico
```text
[Jogador se movimentando no chão]
        │
        ▼ (chance aleatória / cooldown respeitado)
[Evento de Tropeço disparado]
        │
        ├──► Captura velocidade atual (se correndo, aplica impulso/deslize)
        ├──► Bloqueia/reduz controles de movimento e ações
        ├──► Aplica animação / pose / câmera / som / partículas de queda
        ▼
[Temporizador de incapacitação expira]
        │
        ▼
[Jogador se levanta e controles padrão são restaurados]
```

---

## 4. Pontos em Aberto (A Definir com o Usuário)
- **Condições de gatilho:** Chance base andando vs. correndo, cooldown mínimo entre tropeços, se terreno/blocos (ex.: gelo, lama, degraus) influenciam.
- **Duração da incapacitação:** Tempo exato no chão e se o jogador pode se levantar mais rápido ou apenas aguardar.
- **Efeitos extras:** Dano leve ao bater em parede/cair, derrubar item da mão, animação customizada vs. nativa, efeitos de câmera/som.
- **Configurabilidade:** Comandos de debug (`/trip trigger`, `/trip config`) e/ou arquivo de configuração para uso em modpacks.
