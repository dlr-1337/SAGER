## Context

Desde a mudança `whatsapp-authorization`, o detalhe da saída longa tem quatro passos para o supervisor: "Autorização do responsável", "Decisão", "Saída" e "Volta". A conferência e a aprovação já são duas requisições: `POST .../autorizacao/arquivos/{fileId}/conferencia` e `POST .../decisao` com `APPROVE`. Cada uma grava histórico e auditoria. O servidor só aprova com autorização conferida na revisão atual, responsável elegível e arquivos íntegros.

Em 04/12/2026, o Guilherme pediu menos passos na saída longa, e o dono escolheu juntar a conferência e a aprovação. A monografia de 10/11/2026 descreve os dois como atos separados (RF016, RN04, UC07 e Figura 31).

## Goals / Non-Goals

**Goals:**
- Um passo só, "Autorização do responsável", para conferir e aprovar.
- Manter a conferência e a aprovação como dois atos gravados, na ordem, sem mudar a API.
- Deixar claro o que aconteceu quando a aprovação falha depois da conferência.

**Non-Goals:**
- Juntar a aprovação com o registro da saída. A decisão de 19/11/2026 mantém a saída num ato presencial separado.
- Mudar a rejeição, a recusa de arquivo, o anexo manual ou o reenvio.

## Decisions

### D1. Dois atos gravados, um diálogo na tela

A tela confirma a conferência e, com a resposta dela, envia a aprovação.

- **Rejeitada:** um endpoint novo que confere e aprova numa única transação. Seria atômico, mas apagaria a separação que a monografia descreve (RN04 e Figura 31, "requisições separadas") e mudaria a auditoria. O ganho, evitar o estado "conferida e sem decisão", já é coberto por D3.

### D2. Uma declaração e um botão de ação

O diálogo mantém a declaração de conferência como caixa obrigatória. A aprovação é o próprio botão "Conferir e aprovar", que diz o que vai acontecer. O aviso "Aprovar não registra a saída…" aparece no diálogo.

- **Rejeitada:** duas caixas de marcação, uma para conferir e outra para aprovar. Seria mais um clique sem informação nova, contra o pedido de menos passos e contra `simple-screens`.

### D3. Falha da aprovação depois da conferência

Se a aprovação for recusada:
- a tela mostra o pedido como ficou, já conferido;
- a mensagem diz "Autorização conferida, mas a saída não foi aprovada:" seguida do motivo do servidor;
- o mesmo passo oferece "Aprovar saída" e "Rejeitar".

Um conflito de versão continua travando as ações até recarregar, como hoje.

- **Rejeitada:** desfazer a conferência quando a aprovação falha. A conferência é uma declaração humana verdadeira sobre o arquivo. Apagá-la esconderia um ato gravado, e a auditoria só aceita inclusões.

### D4. O passo "Decisão" vira um estado do passo 1

O pedido conferido e ainda sem decisão continua no passo 1, mostrando quem conferiu e quando, com "Aprovar saída" e "Rejeitar". Isso cobre os pedidos antigos e a falha de D3.

- **Rejeitada:** manter o passo "Decisão" só para esses casos. A contagem "Passo 2 de 4" voltaria a aparecer às vezes e confundiria.

### D5. A demonstração acompanha

Na demonstração, "Conferir autorização" vira "Conferir e aprovar". O botão confere e aprova a saída simulada com a mesma declaração. "Aprovar" continua visível e bloqueado antes da conferência, como pede `guardian-authorization`.

- **Rejeitada:** deixar a demonstração como está. Ela mostraria um fluxo diferente do sistema, contra `demo-fidelity`.

## Risks / Trade-offs

- **Estado intermediário:** a aprovação pode falhar entre os dois atos. D3 e D4 deixam esse estado visível e trabalhável.
- **Menos pausa entre conferir e aprovar:** o supervisor aprova no mesmo diálogo em que declara a conferência. Para manter a revisão atenta, o diálogo mostra o resumo do pedido e do arquivo e exige a declaração.

## Pendências da instituição e do autor

- **Monografia:** o cap. 7 mostra "Confirmar conferência" e "Aprovar saída" em passos separados. O autor decide se atualiza o texto e as figuras das telas. RF016, RN04, UC07 e a Figura 31 continuam corretos, porque os atos seguem separados no registro.
- **Assistência Estudantil:** validar com a Cristiane, na homologação, se aprovar junto com a conferência atende à rotina.
