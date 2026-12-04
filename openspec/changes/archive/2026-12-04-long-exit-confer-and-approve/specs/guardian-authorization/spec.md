## MODIFIED Requirements

### Requirement: Decisão separada da conferência

A aprovação MUST continuar sendo um ato próprio de supervisor, gravado à parte e depois da conferência, com autor, hora e auditoria próprios, mesmo quando os dois saem do mesmo diálogo. Ela MUST exigir autorização conferida na revisão atual, responsável ainda elegível e arquivos íntegros, e a recusa da aprovação MUST NOT desfazer a conferência.

#### Scenario: Aprovação após conferência

- **GIVEN** uma autorização conferida na revisão atual
- **WHEN** o supervisor aprova o pedido
- **THEN** o pedido passa a aprovado

#### Scenario: Conferência e aprovação no mesmo diálogo

- **WHEN** o supervisor confirma "Conferir e aprovar" num arquivo candidato da revisão atual
- **THEN** a auditoria e o histórico registram a conferência e, depois dela, a aprovação, como dois atos do mesmo supervisor

#### Scenario: Arquivo alterado no armazenamento

- **GIVEN** uma autorização conferida cujo arquivo foi alterado em disco
- **WHEN** o supervisor aprova o pedido
- **THEN** o sistema recusa com `document_unavailable`
- **AND** a autorização continua conferida
