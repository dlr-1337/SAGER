## 1. Gateway e API

- [x] 1.1 Em `WhatsAppGateway`/`WahaWhatsAppGateway`, adicionar `disconnectSession()`: `POST /api/sessions/{s}/logout`, tolerando 404, e depois `POST /api/sessions/{s}/stop` (D1).

  Verificação: `IntegrationProviderContractTest` confere as duas rotas na ordem e o 404 tolerado.
- [x] 1.2 Criar `POST /api/v1/conversas/sessao/desconexao`, só para supervisor e com CSRF.
  - Com o gateway aceitando, grava a sessão STOPPED sem `linked_at` e audita `END`/`ended` com o supervisor (D2, D3).
  - Gateway sem resposta: 503 `gateway_unreachable`, sem gravar estado nem auditoria (D4).

  Verificação: `ConversationApiIntegrationTest` cobre supervisor, gestor e residente (403), CSRF, estado gravado, auditoria única (a leitura seguinte da reconciliação não audita de novo) e gateway fora do ar.

## 2. Tela de conexão

- [x] 2.1 Em `conversations-local.pages.ts`, mostrar "Desconectar" quando a sessão não está parada, com confirmação; trocar o aviso "O SAGER não desvincula o número" (D5).

  Verificação: `e2e/conversations-local.spec.ts` confere o botão em WORKING, a ausência em STOPPED, o cancelamento sem chamada e a confirmação com a chamada e a tela parada.

## 3. Textos e documentos

- [x] 3.1 Atualizar `docs/MANUAL.md` e `docs/whatsapp/OPERACAO.md` com a desconexão pelo sistema.

  Verificação: `rg -n "não desvincula" frontend/src docs` não acha o texto antigo.

## 4. Validação

- [x] 4.1 Rodar o backend (`./mvnw -B -ntp verify`), `npm run build`, `npm test -- --watch=false` e os Playwright de conversas.

  Verificação: todos passam.
- [x] 4.2 Rodar `npx @fission-ai/openspec@2.0.0 validate whatsapp-disconnect --strict`.

  Verificação: sem erros.
