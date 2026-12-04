# simple-screens Specification

## Purpose
Manter as telas do SAGER simples para servidores com pouca prática com computador e para quem tem TDAH: uma frase de orientação por tela, formulário de cadastro só quando pedido, tarefas longas em passos, só a ação do momento à vista, confirmações em uma frase e cor de situação com legenda. As telas próprias do modo demonstração (RF027) ficam como estão.

## Requirements

### Requirement: Formulário de cadastro só quando pedido

No acesso por conta, uma tela de lista MUST NOT abrir com formulário de cadastro à vista: ela SHALL mostrar a lista e um botão de cadastro, e o formulário só aparece quando o usuário clica nele ou em Editar. Salvar com sucesso e Cancelar SHALL fechar o formulário e voltar à lista.

#### Scenario: Cursos ao abrir

- **WHEN** o gestor abre Cursos
- **THEN** ele vê a lista de cursos e o botão "Cadastrar curso", sem nenhum campo de cadastro

#### Scenario: Cadastrar curso

- **GIVEN** a tela de Cursos aberta
- **WHEN** o gestor clica em "Cadastrar curso", preenche o curso e salva
- **THEN** o formulário fecha e o curso novo aparece na lista

#### Scenario: Editar e cancelar

- **GIVEN** o formulário aberto pelo Editar de um curso, já preenchido com ele
- **WHEN** o gestor clica em Cancelar
- **THEN** o formulário fecha e o curso continua como estava

#### Scenario: Advertências ao abrir

- **WHEN** o supervisor abre Advertências
- **THEN** ele vê a lista e o botão "Nova advertência", sem campos de advertência, e o formulário só aparece depois do clique

### Requirement: Uma frase de orientação por tela

No acesso por conta, cada tela, exceto a Ajuda, SHALL ter no máximo uma frase de orientação de até 20 palavras abaixo do título. Explicações mais longas SHALL ficar na Ajuda ou num "Saiba mais" recolhido ao abrir a tela. Avisos de erro, de conflito e de prazo continuam à vista.

#### Scenario: Cabeçalho da tela

- **WHEN** o supervisor abre Advertências
- **THEN** abaixo do título há uma única frase, de até 20 palavras

#### Scenario: Explicação longa

- **GIVEN** uma tela com explicação de mais de uma frase
- **WHEN** o usuário abre a tela
- **THEN** a explicação está recolhida em "Saiba mais" e só aparece depois do clique

#### Scenario: Prazo continua à vista

- **GIVEN** uma saída curta aguardando análise, com prazo para iniciar
- **WHEN** o supervisor abre o detalhe
- **THEN** o prazo aparece à vista, fora de "Saiba mais"

### Requirement: Confirmação em uma frase

Toda pergunta de confirmação SHALL dizer em uma frase o que vai acontecer, e o botão de confirmar SHALL ter o nome da ação, sem repetir regras que a tela já mostrou. Os campos exigidos pela regra, como justificativa ou observação, continuam no diálogo.

#### Scenario: Cancelar um pedido

- **WHEN** o supervisor clica em "Cancelar pedido" numa saída aguardando análise
- **THEN** o diálogo diz em uma frase que o pedido será cancelado e o botão de confirmar se chama "Cancelar pedido"
- **AND** o botão que só fecha o diálogo se chama "Voltar"

### Requirement: Cor de cada situação

No acesso por conta, toda etiqueta de situação de saídas, chamada noturna, notificações, advertências, termos, avisos e comunicações do residente SHALL ter o tom do seu significado: atenção para o que espera alguém, informação para o que está em curso, sucesso para o que terminou bem ou vale, perigo para rejeição, falha ou atraso e neutro para o que acabou sem efeito. O texto da situação MUST continuar escrito na etiqueta.

#### Scenario: Saídas

- **WHEN** o supervisor abre a lista de saídas
- **THEN** "Aguardando análise" aparece em amarelo, "Aprovada" e "Em andamento" em azul, "Atrasada" em vermelho, "Retorno confirmado" em verde, "Retorno confirmado com atraso" em amarelo, "Rejeitada" em vermelho e "Cancelada" e "Expirada" em cinza, cada uma com o nome escrito

#### Scenario: Chamada noturna

- **WHEN** o supervisor abre uma chamada aberta e depois uma fechada
- **THEN** "Aberta" aparece em amarelo e "Fechada" em verde

#### Scenario: Comunicações

- **WHEN** o supervisor abre notificações, avisos e advertências
- **THEN** a notificação "Pendente" aparece em amarelo, "Arquivada" em cinza, o aviso "Publicado" em verde, "Rascunho" e "Retirado" em cinza e a advertência "Anulada" em cinza

#### Scenario: Arquivos da saída longa

- **WHEN** o supervisor abre uma saída longa com um arquivo aguardando conferência e outro recusado
- **THEN** "Aguardando conferência" aparece em amarelo, "Arquivo recusado" em vermelho e a situação da autorização na cor do seu nome

### Requirement: Legenda das cores

Cada tela com etiquetas de situação SHALL ter a legenda "O que significa cada cor?", recolhida ao abrir a tela, com uma linha para cada situação que a tela pode mostrar: a etiqueta, na mesma cor e com o mesmo nome da lista, e uma frase curta do que ela quer dizer.

#### Scenario: Legenda das saídas

- **GIVEN** a lista de saídas aberta, com a legenda fechada
- **WHEN** o supervisor abre "O que significa cada cor?"
- **THEN** ele vê uma linha para cada situação de saída, com a etiqueta colorida e o significado

#### Scenario: Legenda no detalhe

- **WHEN** o supervisor abre o detalhe de uma saída, notificação, aviso, advertência ou termo, ou o residente abre uma comunicação sua
- **THEN** a tela tem a legenda "O que significa cada cor?", fechada, com as situações que o detalhe pode mostrar

### Requirement: Mesmo nome no filtro e na lista

O nome de uma situação SHALL ser o mesmo no filtro, na etiqueta da lista, no detalhe e na legenda da mesma tela.

#### Scenario: Advertência valendo

- **WHEN** o supervisor abre o filtro de situação das advertências
- **THEN** as opções são "Valendo" e "Anulada", os mesmos nomes das etiquetas da lista

#### Scenario: Comunicações do residente

- **WHEN** o residente abre o filtro de situação das próprias comunicações
- **THEN** a opção da comunicação em vigor se chama "Valendo", como na lista

### Requirement: Rejeitar e recusar em vermelho

Os botões que rejeitam um pedido de saída ou recusam um arquivo de autorização SHALL usar o estilo de perigo, em vermelho, com o nome da ação escrito, e MUST NOT ser o botão principal da tela. No diálogo que confirma rejeitar, recusar ou cancelar um pedido, o botão de confirmar SHALL usar o mesmo estilo de perigo.

#### Scenario: Saída curta aguardando análise

- **WHEN** o supervisor abre uma saída curta aguardando análise
- **THEN** "Registrar saída" é o botão principal e "Rejeitar" aparece em vermelho ao lado

### Requirement: Avaliação de limpeza em três passos

A avaliação de limpeza nova SHALL ser feita em três passos, um por vez, com "Passo N de 3", Voltar e Continuar: "Qual quarto?" (alojamento, casa ou bloco e quarto), "Notas" (os quatro critérios, a média calculada e a observação) e "Conferir e salvar". Continuar MUST NOT avançar com campo inválido do passo, e Voltar mantém o que foi preenchido. A correção começa em "Notas", com o quarto fixo.

#### Scenario: Primeiro passo

- **WHEN** o supervisor abre uma avaliação nova
- **THEN** ele vê só "Passo 1 de 3: Qual quarto?", sem os critérios, e Continuar sem quarto escolhido pede para escolher o quarto

#### Scenario: Notas com média

- **GIVEN** um quarto escolhido no passo 1
- **WHEN** o supervisor clica em Continuar e preenche 8, 7, 9 e 6,5
- **THEN** ele vê os quatro critérios, a observação e a média 7,63

#### Scenario: Conferir e voltar

- **GIVEN** o passo 3 com o quarto, as quatro notas, a média e a observação
- **WHEN** o supervisor clica em Voltar
- **THEN** o passo 2 aparece com as notas que ele já tinha preenchido

#### Scenario: Avaliação de outro dia

- **WHEN** o supervisor abre uma avaliação nova
- **THEN** a avaliação de outro dia fica recolhida no passo 1 e, ao abri-la, pede a data e hora e o motivo do registro depois

#### Scenario: Correção

- **WHEN** o supervisor corrige uma avaliação existente
- **THEN** a tela começa em "Notas", com o quarto fixo, e o motivo da correção é pedido em "Conferir e salvar"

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

### Requirement: Detalhes recolhidos da saída longa

O histórico, o documento enviado, os arquivos já decididos, os arquivos sem vínculo e "Cancelar pedido" SHALL ficar em "Mais detalhes", recolhido ao abrir o detalhe da saída longa. "Anexar arquivo" SHALL ficar à vista no passo "Autorização do responsável", com ou sem o aviso de entrega não confirmada.

#### Scenario: Abrir o detalhe

- **WHEN** o supervisor abre uma saída longa
- **THEN** "Mais detalhes" está fechado

#### Scenario: Entrega não confirmada

- **GIVEN** um documento enviado há 20 minutos sem confirmação de entrega
- **WHEN** o supervisor abre o detalhe
- **THEN** a tela avisa e mostra "Anexar arquivo" à vista, fora de "Mais detalhes"

### Requirement: Saída curta com só a ação do momento

No detalhe da saída curta, o supervisor SHALL ver o resumo do pedido e só a ação do momento, em dois passos. No passo "Saída", com o pedido aguardando análise, aparecem "Registrar saída" e "Rejeitar" e a frase para registrar a saída quando o residente se apresentar. No passo "Volta", com a saída em andamento, aparece só "Registrar volta". O histórico e "Cancelar pedido" ficam em "Mais detalhes", recolhido.

#### Scenario: Pedido para sair agora aprovado

- **GIVEN** uma saída curta pedida para agora, aguardando análise
- **WHEN** o supervisor abre o detalhe
- **THEN** ele vê "Passo 1 de 2", "Registre a saída quando o residente se apresentar.", "Registrar saída" e "Rejeitar"

#### Scenario: Saída registrada

- **GIVEN** o supervisor no passo "Saída", com o residente na frente dele
- **WHEN** ele clica em "Registrar saída" e confirma "Agora"
- **THEN** a tela diz "Saída registrada. Volta até" com a data e a hora, e passa ao "Passo 2 de 2", com só "Registrar volta"

#### Scenario: Saída agendada na hora

- **GIVEN** uma saída curta agendada e aprovada antes de 20/11/2026, cuja partida pedida chegou
- **WHEN** o supervisor abre o detalhe
- **THEN** a única ação à vista é "Registrar saída"

#### Scenario: Saída em andamento

- **GIVEN** uma saída curta em andamento
- **WHEN** o supervisor abre o detalhe
- **THEN** a única ação à vista é "Registrar volta" e o histórico está recolhido em "Mais detalhes"

#### Scenario: Conflito de edição

- **GIVEN** outra pessoa alterou o pedido enquanto o detalhe estava aberto
- **WHEN** o supervisor tenta registrar a volta
- **THEN** a tela informa a alteração e oferece "Recarregar dados"

### Requirement: Filtros da chamada noturna

A chamada noturna SHALL oferecer a busca por nome ou matrícula à vista e só casa ou bloco e quarto em "Mais filtros", sem filtro por marcação.

#### Scenario: Abrir os filtros da chamada

- **GIVEN** uma chamada aberta
- **WHEN** o supervisor abre "Mais filtros"
- **THEN** ele vê casa ou bloco e quarto, e não vê "Marcação"

### Requirement: Cabeçalho e menu sempre à vista

Nas telas internas, o cabeçalho com a marca, "Sair" e "Menu" SHALL ficar no topo da janela enquanto a página rola. No computador, o menu lateral SHALL ficar ao lado do conteúdo com a altura da janela; quando a lista não couber, só ela rola, e o botão de sair fica à vista ao pé. A página MUST continuar rolando pela janela, e um item focado MUST NOT ficar escondido sob o cabeçalho.

#### Scenario: Lista longa no computador

- **GIVEN** o supervisor numa tela com mais dados que a janela
- **WHEN** ele rola até o fim da página
- **THEN** o cabeçalho, o menu lateral e o botão de sair continuam à vista

#### Scenario: Celular

- **GIVEN** o supervisor no celular, numa tela rolada até o fim
- **WHEN** ele olha o topo da tela
- **THEN** "Menu" está à vista e abre a gaveta com o botão de sair

#### Scenario: Foco pelo teclado

- **GIVEN** uma tela rolada até o fim
- **WHEN** o foco vai para um item do topo do conteúdo
- **THEN** o item aparece abaixo do cabeçalho

#### Scenario: Menu com contadores numa janela baixa

- **GIVEN** o supervisor com contadores no menu, numa janela de 1000 por 560 px
- **WHEN** a lista do menu lateral não cabe na altura
- **THEN** a lista rola, e cada nome fica dentro do próprio item, sem cobrir o item vizinho

### Requirement: Acesso sem rolar

A tela de acesso SHALL caber na altura visível da janela, sem rolar, a partir de 360 por 640 px no celular e de 1024 por 600 px no computador. Em telas menores, com o teclado aberto ou com zoom, a página MUST continuar rolando, sem esconder nenhuma parte do formulário.

#### Scenario: Celular pequeno

- **GIVEN** o acesso de produção numa tela de 360 por 640 px
- **WHEN** a tela abre
- **THEN** usuário, senha, "Entrar" e os links de ajuda aparecem sem rolar

#### Scenario: Notebook com barra do navegador

- **GIVEN** o acesso de produção numa janela de 1366 por 617 px
- **WHEN** a tela abre
- **THEN** a página não rola

#### Scenario: Tela menor que o formulário

- **GIVEN** o acesso numa tela de 320 por 568 px
- **WHEN** o usuário rola até o fim
- **THEN** o botão "Entrar" e os links de ajuda ficam alcançáveis

### Requirement: Nada vaza no celular

A partir de 320 px de largura, no acesso por conta e na demonstração, a página MUST NOT rolar na horizontal, e nenhum texto, campo, botão, caixa de marcar ou cartão SHALL passar da borda da tela ou do painel, cartão, filtro, diálogo ou item de lista em que está. Tabelas largas rolam dentro da própria caixa. Um diálogo aberto SHALL caber na altura visível, com o conteúdo rolando por dentro e os botões à vista.

#### Scenario: Filtro com datas

- **GIVEN** o supervisor no celular, numa tela de 320 px de largura
- **WHEN** ele escolhe "Escolher datas" em Relatórios ou abre os filtros da limpeza
- **THEN** "Data inicial" e "Data final" ficam dentro do card, sem rolagem horizontal

#### Scenario: Diálogo com a barra do navegador

- **GIVEN** a chamada noturna fora do horário, num celular de 360 px com 600 px de altura visível
- **WHEN** o supervisor clica em "Abrir chamada"
- **THEN** o diálogo cabe na tela, o conteúdo rola por dentro e "Cancelar" e "Abrir chamada" ficam à vista

#### Scenario: Menu no celular

- **WHEN** o usuário abre o Menu num celular de 320 px
- **THEN** a gaveta e todos os itens dela cabem na largura da tela

#### Scenario: Cabeçalho com pendências

- **GIVEN** o supervisor na demonstração, num celular de 320 px, com pendências no menu
- **WHEN** ele olha o cabeçalho
- **THEN** "SAGER", a etiqueta "Demonstração" e o botão "Menu" com o número ficam lado a lado, sem um cobrir o outro

### Requirement: Botões de decisão no mesmo padrão

Nas decisões do supervisor da notificação de ocorrência, da avaliação de limpeza, do aviso, da advertência e do termo, os botões SHALL ficar num grupo só, com a ação principal primeiro e destacada e as outras na ordem do fluxo, todos do mesmo tamanho, alinhados numa grade e com o texto quebrando dentro do botão. No celular, cada botão SHALL ocupar a largura do painel. Links de consulta ficam fora do grupo.

#### Scenario: Notificação pendente no celular

- **GIVEN** uma notificação de ocorrência pendente, aberta num celular de 360 px
- **WHEN** o supervisor olha "Decisão do supervisor"
- **THEN** ele vê, um por linha e com a mesma largura e altura, "Criar advertência" em destaque, "Registrar visualização", "Iniciar análise" e "Arquivar com justificativa"

#### Scenario: Avaliação de limpeza

- **WHEN** o supervisor abre uma avaliação de limpeza no celular
- **THEN** "Corrigir com justificativa" ocupa a largura do painel e "Ver ranking deste período" fica abaixo, como link

#### Scenario: Computador

- **GIVEN** a notificação de ocorrência aberta no computador
- **WHEN** o supervisor olha "Decisão do supervisor"
- **THEN** os botões ficam juntos, do mesmo tamanho e alinhados, com "Criar advertência" primeiro

### Requirement: Confirmação marcada em caixa

Num diálogo, a declaração com caixa de marcar SHALL ficar numa caixa com a largura e o recuo dos avisos do mesmo diálogo, com a marca à esquerda e o texto quebrando a linha ao lado dela. A caixa marcada SHALL mudar de cor, e o texto da declaração MUST continuar o mesmo.

#### Scenario: Chamada fora do horário

- **GIVEN** o diálogo "A chamada será aberta." fora do horário, num celular de 320 px
- **WHEN** o supervisor rola até a confirmação
- **THEN** "Confirmo o registro fora do horário da chamada (22h às 23h30)." aparece numa caixa da largura do aviso amarelo, com o texto quebrado em linhas dentro dela

### Requirement: Aviso ao residente depois do pedido de saída curta

Depois de enviar um pedido de saída curta, o residente SHALL ver uma janela "Pedido enviado" dizendo para ir até o supervisor quando quiser sair e que as 3 horas só começam quando ele registrar a saída. No detalhe do pedido que espera o registro da saída, "Apresente-se ao supervisor" SHALL ser o título do passo, em destaque, no lugar de "O que você pode fazer".

#### Scenario: Pedido enviado

- **WHEN** o residente envia um pedido de saída curta
- **THEN** abre a janela "Pedido enviado", que diz para ir até o supervisor quando quiser sair
- **AND** "Entendi" fecha a janela, e recarregar a página não a abre de novo

#### Scenario: Detalhe do pedido

- **GIVEN** uma saída curta do residente aguardando o registro da saída
- **WHEN** ele abre o detalhe
- **THEN** o título do passo é "Apresente-se ao supervisor", seguido de "Mudar pedido" e "Cancelar pedido"
- **AND** a tela não mostra "O que você pode fazer"
