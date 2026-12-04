## Why

Em 04/12/2026 o dono pediu a opção de desconectar o WhatsApp pelo SAGER. A tela "Conexão do WhatsApp" só inicia a sessão e mostra o QR, e diz que "O SAGER não desvincula o número", mandando usar o celular. Sem desconectar pelo sistema:
- o número continua recebendo mensagens de qualquer contato, e elas voltam a encher as conversas depois de cada limpeza;
- quem opera precisa ter o celular da residência na mão para tirar o SAGER dos aparelhos conectados.

Requisito afetado: `whatsapp-gateway`, "Estado da conexão". Regra do AGENTS.md mantida: as rotas de sessão e QR são só do supervisor.

## What Changes

- **Botão "Desconectar"** na tela "Conexão do WhatsApp", para o supervisor, quando a sessão não está parada.
  - Abre uma confirmação que explica o efeito: o número sai dos aparelhos conectados, o SAGER para de enviar e receber mensagens até alguém ler um novo QR, e as conversas gravadas continuam.
  - Some o aviso "O SAGER não desvincula o número".
- **Nova rota** `POST /api/v1/conversas/sessao/desconexao`, só para supervisor, com CSRF.
  - Pede ao gateway para sair da conta (`logout`), o que tira o aparelho da lista do celular, e depois para parar a sessão (`stop`), para o QR não ficar sendo gerado.
  - Grava a sessão como parada e apaga o horário de vínculo. Por isso a reconciliação para de buscar mensagens e, numa nova vinculação, só grava mensagens posteriores a ela.
  - Registra a desconexão na auditoria com o supervisor como autor.
  - Gateway desligado: 503 `gateway_disabled`. Gateway sem resposta: 503 `gateway_unreachable`, sem auditoria de desconexão.
- **Textos:** `docs/MANUAL.md` e `docs/whatsapp/OPERACAO.md`.

Fora do escopo:
- **Apagar conversas pelo sistema:** desconectar não apaga nada. A limpeza do histórico continua sendo uma operação no servidor, feita por quem opera.
- **Excluir a sessão do gateway** (`DELETE /api/sessions/{s}`): apagaria a configuração da sessão, e o início de sessão teria de recriá-la.
- **Demonstração (RF027):** a tela de conexão não existe na demonstração.
- **Retenção das conversas:** segue aguardando decisão institucional.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `whatsapp-gateway`: "Estado da conexão" passa a incluir a desconexão feita pelo supervisor.

## Impact

- **Backend:**
  - `integrations/WhatsAppGateway.java` e `WahaWhatsAppGateway.java` (rotas `logout` e `stop`);
  - `conversations/ConversationController.java`, `ConversationService.java` e `ConversationTransactions.java`.
- **Frontend:**
  - `features/communications/conversations-api.service.ts`;
  - `features/communications/conversations-local.pages.ts` (tela de conexão).
- **Testes:**
  - `IntegrationProviderContractTest`;
  - `ConversationApiIntegrationTest`;
  - `e2e/conversations-local.spec.ts`.
- **Banco:** sem migração. A auditoria usa a ação `END` e o campo `ended`, já aceitos para a sessão do WhatsApp.
