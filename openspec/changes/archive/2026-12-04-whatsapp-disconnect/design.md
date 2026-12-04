## Context

A sessão do WhatsApp é controlada pelo gateway auto-hospedado (WAHA, motor GOWS). Hoje:
- o SAGER inicia a sessão (`start`, ou `restart` quando ela está em FAILED) e mostra o QR;
- `sager_whatsapp_session` guarda o estado, o horário do último evento e o horário de vínculo (`linked_at`);
- a reconciliação só roda com a sessão em WORKING e `linked_at` preenchido, e só grava mensagens enviadas depois do vínculo;
- uma queda de WORKING para outro estado gera uma auditoria de sistema (`END`, campo `ended`).

A documentação do WAHA para as rotas de sessão diz:
- `POST /api/sessions/{s}/logout`: sai da conta. Se a sessão está em WORKING, tira o aparelho da lista de aparelhos conectados do celular. Se ela está rodando, recomeça do zero e volta a pedir QR.
- `POST /api/sessions/{s}/stop`: para a sessão sem sair da conta. A operação é idempotente.
- `DELETE /api/sessions/{s}`: sai da conta e apaga a configuração.

## Goals / Non-Goals

**Goals:**
- O supervisor desconecta o número pela tela, com confirmação.
- Depois de desconectar, o SAGER não recebe, não envia e não reconcilia nada até um novo QR.
- A desconexão aparece na auditoria uma vez, com o supervisor como autor.

**Non-Goals:**
- Apagar conversas, mensagens ou arquivos.
- Trocar o número por um fluxo próprio. Um novo QR continua sendo o caminho.

## Decisions

### D1. `logout` seguido de `stop`

O gateway primeiro sai da conta, enquanto a sessão ainda está em WORKING, e depois para. Assim o aparelho some do celular e a sessão não fica gerando QR sem ninguém olhando. Se a sessão não existe no gateway, `logout` responde 404 e a desconexão segue, porque não há o que desvincular.

- **Rejeitada: só `stop`.** O SAGER continuaria na lista de aparelhos conectados do celular, e um novo início reconectaria a mesma conta sem QR. Para quem pediu "desconectar", isso é surpresa.
- **Rejeitada: `DELETE`.** Também sai da conta, mas apaga a configuração da sessão (webhooks e metadados). O início de sessão do SAGER recriaria a sessão sem essa configuração, que vem do ambiente do gateway.

### D2. Estado gravado na hora, com o vínculo apagado

Na mesma transação da auditoria, a rota grava a sessão como STOPPED, com `status_at` igual ao momento da desconexão e `linked_at` nulo.
- Eventos atrasados, com horário anterior, não reabrem a sessão.
- A reconciliação para na hora, sem esperar a próxima leitura.
- Numa nova vinculação, só entram mensagens posteriores a ela.

Como o estado gravado deixa de ser WORKING, a leitura seguinte da reconciliação não gera outra auditoria de encerramento.

- **Rejeitada: esperar o webhook ou a reconciliação mudarem o estado.** Por até 2 minutos a reconciliação ainda poderia buscar mensagens. Além disso, a auditoria sairia como sistema, sem o supervisor como autor.

### D3. Auditoria `END` com o campo `ended`, sem migração

A desconexão é registrada como `END` no recurso `WHATSAPP_SESSION`, com o campo `ended` e o supervisor como autor. A restrição do banco já aceita esse campo desde a V27, e o autor distingue a desconexão humana do encerramento detectado pelo sistema.

- **Rejeitada:** um campo novo, `disconnected`. Exigiria uma migração para alargar a restrição `sager_audit_event_changed_fields_allowed` só para trocar o nome do campo.

### D4. Auditoria só depois do gateway aceitar

Se o gateway não responde, a rota devolve 503 e não grava nem o estado nem a auditoria, porque nada mudou.

- **Rejeitada:** auditar a tentativa antes, como faz o início de sessão. No início, a tentativa entrega o QR e por isso precisa de rastro. Na desconexão, uma auditoria `END` sem desconexão real seria falsa.

### D5. Botão com confirmação, visível quando a sessão não está parada

"Desconectar" aparece em WORKING e também em STARTING, SCAN_QR_CODE, PASSKEY e FAILED, para parar uma vinculação esquecida. Ele não aparece em STOPPED nem com o gateway desligado. A confirmação usa o diálogo já usado nas conversas.

- **Rejeitada: botão sem confirmação.** Desconectar exige um novo QR no celular da residência para voltar, então o clique acidental custa caro.

## Risks / Trade-offs

- **`logout` com o celular desligado:** o WAHA sai da conta localmente, mas o aparelho pode continuar na lista do celular até o WhatsApp sincronizar. Mitigação: o manual orienta conferir em "Aparelhos conectados".
- **Corrida entre o recomeço do `logout` e o `stop`:** se o gateway terminar de recomeçar depois do `stop`, a sessão pode voltar a SCAN_QR_CODE. A tela lê o estado ao vivo e mostra "Desconectar" de novo nesse caso.

## O que falta decidir

- **Instituição:** quem pode desconectar o número da residência e quando. Hoje, qualquer supervisor, com registro na auditoria.
- **Operador:** a limpeza do histórico continua sendo uma operação no servidor, fora do sistema, até a instituição decidir a retenção das conversas.
