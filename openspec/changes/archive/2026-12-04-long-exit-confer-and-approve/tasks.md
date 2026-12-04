## 1. Tela do supervisor (acesso por conta)

- [x] 1.1 Em `long-exit-detail.component.ts`:
  - reduzir os passos a "Autorização do responsável", "Saída" e "Volta";
  - no passo 1, mostrar o estado conferido com "Aprovar saída" e "Rejeitar" (D4).

  Verificação: `long-exit-detail.component.spec.ts`, cenários "Passo 1 de 3" e "conferida e sem decisão".
- [x] 1.2 Trocar "Confirmar conferência" por "Conferir e aprovar":
  - o diálogo traz o resumo, a declaração, a justificativa quando o telefone diverge e o aviso de que aprovar não registra a saída;
  - ao confirmar, grava a conferência e depois a aprovação (D1, D2).

  Verificação: Vitest confere a ordem das duas chamadas e a mensagem; `e2e/long-exits-local.spec.ts` confere o histórico com os dois registros e o "Passo 2 de 3".
- [x] 1.3 Quando a aprovação falha depois da conferência, mostrar o pedido conferido, a mensagem "Autorização conferida, mas a saída não foi aprovada:" e as ações do passo 1 (D3).

  Verificação: Vitest com a aprovação recusada (`guardian_not_eligible`).

## 2. Demonstração

- [x] 2.1 Em `exit-detail.component.ts`, "Conferir autorização" passa a "Conferir e aprovar" e confere e aprova a saída simulada. "Aprovar" segue bloqueado antes da conferência (D5).

  Verificação: `e2e/journeys.spec.ts`, cenário "aprovação longa bloqueada até a conferência".

## 3. Textos e documentos

- [x] 3.1 Atualizar o guia "Conferir e aprovar a saída longa" da Ajuda (`portal.pages.ts`), `docs/MANUAL.md` e o trecho da saída longa em `AGENTS.md`.

  Verificação: `rg -n "Confirmar conferência|passo \"Decisão\"" frontend/src docs AGENTS.md` não acha texto do fluxo antigo.

## 4. Validação

- [x] 4.1 Rodar `npm run build`, `npm test -- --watch=false` e os Playwright de saídas, jornadas e celular.

  Verificação: todos passam.
- [x] 4.2 Rodar `npx @fission-ai/openspec@2.0.0 validate long-exit-confer-and-approve --strict`.

  Verificação: sem erros.
