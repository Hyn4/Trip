# Backlog — Trip

## Fundação & Mecânica Principal
- [ ] Definir parâmetros iniciais com o usuário (chance, cooldown, duração da incapacitação, multiplicador de embalo, gatilhos).
- [ ] Criar `TripComponent` e `PlayerJoinSystem` para anexar estado de tropeço aos jogadores.
- [ ] Implementar detecção de movimento/corrida no chão e sorteio aleatório de tropeço com cooldown.
- [ ] Implementar estado de queda/incapacitação (restrição de movimento via `MovementManager`, preservação de velocidade/impulso horizontal, timer de recuperação).
- [ ] Adicionar feedback audiovisual (animação/pose, som, partículas e/ou efeito de câmera).
- [ ] Adicionar comandos de debug/teste (`/trip now`, `/trip toggle`, `/trip status`).
- [ ] Adicionar testes unitários para lógica pura (cálculo de probabilidade, cooldown e preservação de momentum).
