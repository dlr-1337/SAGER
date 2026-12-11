## Context

Motivação em proposal.md. Hoje o índice tem 12 skills do OpenSpec em `.agents/skills/`, as mesmas 12 em `.claude/skills/` e 6 arquivos em `.impeccable/` (configuração, medida do canvas e 4 maquetes). Nenhum script, build, teste ou etapa do `./sager ci` lê essas pastas.

## Goals / Non-Goals

**Goals:**
- a página inicial do repositório mostrar só o que é do SAGER: código, infraestrutura, especificações e documentação.

**Non-Goals:**
- mudar o fluxo OpenSpec ou as ferramentas de quem desenvolve.

## Decisions

### D1. As três pastas ficam só na máquina de quem desenvolve

`git rm -r --cached` tira os arquivos do índice e mantém as cópias locais. O `.gitignore` ignora `/.agents/`, `/.claude/` e `/.impeccable/` inteiras, e as regras parciais dessas pastas saem.

*Rejeitada:* manter as pastas versionadas (decisão 8 de `clean-up-documentation`). Elas continuariam no topo da página do repositório, que vai ser compartilhada no projeto de extensão.

### D2. Skills do OpenSpec geradas na máquina

Num clone novo, `npx @fission-ai/openspec@2.0.0 update` gera as skills. O `AGENTS.md` passa a dizer isso. O CI só roda `openspec validate`, que não usa as skills.

*Rejeitada:* copiar as skills para outra pasta versionada, como `docs/`. Seria uma segunda cópia para manter igual à versão do OpenSpec.

### D3. Direção visual só em `PRODUCT.md` e `DESIGN.md`

A medida do canvas citada no `DESIGN.md` já está resumida no próprio texto (fontes, espaçamentos, raios). O caminho `.impeccable/build/spec.json` sai, e a frase passa a dizer que a composição foi medida a partir do canvas. As 3 maquetes que o texto linka (Início B, saída longa e avisos no celular) vão para `docs/design/`, com os mesmos nomes; a quarta maquete e o arquivo de metadados ficam só na pasta local.

*Rejeitada:* manter o caminho no texto. Seria um link para um arquivo que não está no repositório.

## Risks / Trade-offs

- [Duas máquinas com versões diferentes das skills] → As skills vêm da versão fixa do OpenSpec (2.0.0), a mesma do CI.
- [Links do `DESIGN.md` quebrados num clone novo] → As 3 maquetes citadas passam para `docs/design/` (D3).

## Decisões pendentes

Nenhuma da instituição. O grupo decide quando compartilhar o link do repositório no projeto de extensão.
