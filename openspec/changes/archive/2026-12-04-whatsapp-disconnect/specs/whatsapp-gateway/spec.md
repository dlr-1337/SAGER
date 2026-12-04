## MODIFIED Requirements

### Requirement: Estado da conexão

O sistema SHALL mostrar a supervisores o estado da sessão, o QR de vinculação e o motivo de queda, considerando também o tempo sem eventos, e SHALL permitir que o supervisor desconecte o número. Desconectar MUST tirar o SAGER dos aparelhos conectados, deixar a sessão parada até um novo QR e manter as conversas gravadas. O sistema MUST registrar em auditoria o início da vinculação, a desconexão e o encerramento da sessão.

#### Scenario: Sessão aguardando vinculação

- **GIVEN** uma sessão em SCAN_QR_CODE
- **WHEN** o supervisor abre a tela de conexão
- **THEN** a tela mostra o QR e as orientações de vinculação

#### Scenario: Passkey exigida

- **GIVEN** uma sessão em PASSKEY_REQUIRED
- **WHEN** o supervisor abre a tela de conexão
- **THEN** a tela informa que o dono do número precisa concluir a confirmação no aparelho

#### Scenario: Sessão em falha

- **GIVEN** uma sessão em FAILED
- **WHEN** o supervisor inicia a sessão
- **THEN** o sistema usa a rota de reinício do gateway, porque a rota de início não tem efeito nesse estado

#### Scenario: Leitura periódica não é evento

- **WHEN** a reconciliação lê o estado da sessão
- **THEN** o horário do último evento recebido não muda

#### Scenario: Fim da sessão

- **GIVEN** uma sessão em WORKING
- **WHEN** um webhook ou a reconciliação informa outro estado
- **THEN** o encerramento fica registrado em auditoria uma vez

#### Scenario: Acesso sem perfil

- **WHEN** um usuário que não é supervisor pede o QR
- **THEN** o sistema recusa com 403

#### Scenario: Desconectar o número

- **GIVEN** uma sessão em WORKING
- **WHEN** o supervisor confirma "Desconectar"
- **THEN** o gateway desfaz a vinculação e para a sessão
- **AND** a tela mostra a sessão parada, sem horário de vínculo, com "Iniciar sessão"
- **AND** a auditoria registra a desconexão com o supervisor como autor, uma vez

#### Scenario: Desconexão mantém o histórico

- **GIVEN** conversas e arquivos de autorização gravados
- **WHEN** o supervisor desconecta o número
- **THEN** as conversas e os arquivos continuam gravados
- **AND** a reconciliação não busca mensagens até um novo QR ser lido

#### Scenario: Desconectar sem perfil

- **WHEN** um gestor ou residente pede para desconectar o número
- **THEN** o sistema recusa com 403 e nada é enviado ao gateway

#### Scenario: Gateway fora do ar ao desconectar

- **GIVEN** um gateway que não responde
- **WHEN** o supervisor pede para desconectar o número
- **THEN** o sistema responde 503 com `gateway_unreachable` e não registra a desconexão
