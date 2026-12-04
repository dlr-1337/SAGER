## Why

Em 04/12/2026, num áudio no grupo do TCC, o Guilherme disse que a saída longa "tem muitos passos, muito complexos" e pediu para diminuir. Hoje o supervisor passa por quatro passos na tela do pedido:

1. "Autorização do responsável": baixa o arquivo e clica em "Confirmar conferência".
2. "Decisão": clica em "Aprovar saída".
3. "Saída": registra a saída quando o residente se apresenta.
4. "Volta": registra a volta.

Os passos 1 e 2 acontecem quase sempre juntos, com a mesma pessoa e o mesmo arquivo na tela. O dono escolheu juntar a conferência e a aprovação num passo só.

A monografia (versão de 10/11/2026) trata a conferência e a decisão como atos humanos distintos:
- RF016: conferir "sem decidir a saída";
- RN04: "a aprovação é um ato humano separado e posterior";
- UC07: "registrados em etapas distintas";
- Figura 31: "em requisições separadas".

Esta mudança junta os dois atos **na tela** e mantém os dois **no registro**. O supervisor marca a declaração de conferência e clica em "Conferir e aprovar". A tela grava a conferência e, em seguida, a aprovação, como dois atos com autor, hora e auditoria próprios. Assim o texto da monografia continua valendo, e só os nomes de botões do cap. 7 mudam.

Requisitos e regras afetados:
- `simple-screens`: "Saída longa com só o próximo passo" e "Conferência por arquivo".
- `guardian-authorization`: "Decisão separada da conferência".
- AGENTS.md, "Current Domain Decisions": o trecho "before a separate human approval" da saída longa.

## What Changes

- **Três passos para o supervisor na saída longa:**
  - Passo 1 de 3, "Autorização do responsável": cada arquivo candidato mostra "Baixar arquivo", "Conferir e aprovar" e "Recusar arquivo".
  - Passo 2 de 3, "Saída": sem mudança.
  - Passo 3 de 3, "Volta": sem mudança.
  - Sai o passo "Decisão".
- **Diálogo "Conferir a autorização e aprovar a saída":**
  - Mostra residente, responsável, código do documento, arquivo, origem, recebimento, saída pedida e retorno previsto.
  - Exige a mesma declaração de hoje: "Declaro que conferi o responsável e o documento com o código …".
  - Exige justificativa quando o telefone diverge. Sem divergência, aceita um comentário opcional, que vai para a aprovação.
  - Avisa que aprovar não registra a saída.
- **Dois atos gravados em ordem:**
  - Ao confirmar, a tela envia a conferência e, depois de aceita, a aprovação.
  - O histórico mostra "Autorização conferida por servidor" e, em seguida, "Pedido aprovado".
  - Se o servidor recusar a aprovação (por exemplo, responsável que deixou de ser elegível ou arquivo alterado), a conferência continua gravada. A tela diz que a autorização foi conferida mas a saída não foi aprovada, explica o motivo e mostra "Aprovar saída" e "Rejeitar" no mesmo passo.
- **Pedido já conferido e ainda sem decisão** (pedidos antigos ou a falha acima): o passo 1 mostra "Autorização conferida em … por …", "Aprovar saída" e "Rejeitar".
- **Demonstração (RF027):** o botão "Conferir autorização" passa a "Conferir e aprovar", que confere e aprova a saída simulada. "Aprovar" continua bloqueado antes da conferência, como pede "Rejeição antes da conferência".
- **Texto:** Ajuda (guia "Conferir e aprovar a saída longa"), `docs/MANUAL.md` e `AGENTS.md`.

Fora do escopo:
- **API e banco:** nenhum endpoint, regra do servidor ou migração muda. As duas requisições já existem, e o servidor já exige a conferência na revisão atual antes da aprovação.
- **Registro da saída:** continua um ato separado da aprovação, por decisão do dono em 19/11/2026.
- **Rejeitar e recusar arquivo:** continuam como estão.
- **Saída curta:** já tem dois passos desde 20/11/2026.
- **Monografia:** o cap. 7 cita os botões "Confirmar conferência" e "Aprovar saída" em telas separadas. Atualizar o texto e as figuras das telas é do autor.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `simple-screens`:
  - a saída longa passa a ter três passos;
  - cada arquivo candidato oferece "Conferir e aprovar".
- `guardian-authorization`: a aprovação continua sendo um ato próprio, gravado depois da conferência, mesmo quando sai do mesmo diálogo.

## Impact

- **Frontend:**
  - `features/operations/long-exit-detail.component.ts`;
  - `features/operations/exit-detail.component.ts` (demonstração);
  - `features/portal/portal.pages.ts` (Ajuda).
- **Testes:**
  - `long-exit-detail.component.spec.ts`;
  - `e2e/long-exits-local.spec.ts`;
  - `e2e/journeys.spec.ts`.
- **Documentos:** `docs/MANUAL.md` e `AGENTS.md`.
- **Backend:** nenhum.
- **Dados:** os pedidos já conferidos e ainda sem decisão continuam trabalháveis no passo 1.
