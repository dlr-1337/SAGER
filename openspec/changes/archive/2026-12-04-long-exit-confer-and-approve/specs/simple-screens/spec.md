## MODIFIED Requirements

### Requirement: Saída longa com só o próximo passo

No detalhe da saída longa, o supervisor SHALL ver o resumo do pedido (residente, saída, volta, motivo e responsável) e só o passo atual, de três: "Autorização do responsável", que confere e aprova; "Saída", na saída aprovada, com "Registrar saída" a partir da hora pedida; e, em andamento, "Volta", só com "Registrar volta". "Rejeitar" MUST continuar à vista no primeiro passo, também antes da conferência.

#### Scenario: Sem arquivo recebido

- **GIVEN** uma saída longa aguardando autorização, sem arquivo recebido
- **WHEN** o supervisor abre o detalhe
- **THEN** ele vê "Passo 1 de 3" e o passo "Autorização do responsável" diz "Aguardando o responsável enviar pelo WhatsApp", "Anexar arquivo" fica à vista, "Reenviar documento" fica recolhido em "Outras opções", "Rejeitar" aparece em vermelho e "Aprovar saída" não aparece

#### Scenario: Autorização conferida

- **GIVEN** uma autorização conferida na revisão atual de uma saída longa aguardando análise
- **WHEN** o supervisor abre o detalhe
- **THEN** o passo "Autorização do responsável" mostra quem conferiu e quando, com "Aprovar saída" e "Rejeitar" em vermelho
- **AND** o passo "Decisão" não existe

#### Scenario: Saída agendada antes da hora

- **GIVEN** uma saída longa agendada, aprovada, com partida pedida para daqui a 2 horas
- **WHEN** o supervisor abre o detalhe
- **THEN** ele vê "Passo 2 de 3" e o passo "Saída" mostra "Saída marcada para" com a data e a hora, sem "Registrar saída"

#### Scenario: Pedido para sair agora aprovado

- **GIVEN** uma saída longa com partida imediata, aprovada e sem partida registrada
- **WHEN** o supervisor abre o detalhe
- **THEN** o passo "Saída" diz para registrar a saída quando o residente se apresentar e a única ação à vista é "Registrar saída"

#### Scenario: Saída em andamento

- **GIVEN** uma saída longa em andamento
- **WHEN** o supervisor abre o detalhe
- **THEN** ele vê "Passo 3 de 3" e a única ação à vista é "Registrar volta"

### Requirement: Conferência por arquivo

Cada arquivo candidato SHALL aparecer com "Baixar arquivo", "Conferir e aprovar" e "Recusar arquivo". "Conferir e aprovar" MUST abrir um diálogo com o resumo do pedido e do arquivo, a declaração de que o supervisor conferiu responsável e documento e a justificativa quando o telefone diverge; ao confirmar, grava a conferência e, depois dela, a aprovação. "Recusar arquivo" MUST pedir a justificativa da recusa e não aprova a saída.

#### Scenario: Confirmar a autorização

- **GIVEN** um arquivo candidato da revisão atual, com responsável elegível
- **WHEN** o supervisor clica em "Conferir e aprovar" e confirma a declaração no diálogo
- **THEN** a saída passa a aprovada, sem partida registrada, e a tela passa ao passo "Saída"
- **AND** o histórico mostra "Autorização conferida por servidor" e depois "Pedido aprovado", cada um com sua hora

#### Scenario: Aprovação recusada depois da conferência

- **GIVEN** um arquivo candidato cuja aprovação o servidor recusa depois da conferência
- **WHEN** o supervisor confirma "Conferir e aprovar"
- **THEN** a autorização fica conferida, a saída continua aguardando análise e a tela explica que a saída não foi aprovada e por quê
- **AND** o passo mostra "Aprovar saída" e "Rejeitar"

#### Scenario: Declaração não marcada

- **WHEN** o supervisor tenta confirmar o diálogo sem marcar a declaração
- **THEN** nada é gravado e o diálogo pede a declaração

#### Scenario: Recusar o arquivo

- **WHEN** o supervisor clica em "Recusar arquivo" e informa a justificativa
- **THEN** o arquivo fica recusado e o passo volta a aguardar o responsável
