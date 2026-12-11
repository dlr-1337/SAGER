# Proposal

## Why

Em 11/12/2026, o grupo pediu um repositório com cara de produto antes de compartilhar o link no projeto de extensão de implantação. A página inicial do GitHub lista primeiro as pastas `.agents/`, `.claude/` e `.impeccable/`. Elas guardam configuração de ferramentas de quem desenvolve, não código nem documentação do SAGER, e a linha de cada pasta mostra mensagens de commit de manutenção interna.

## What Changes

- `.agents/skills/`, `.claude/skills/` e `.impeccable/` (31 arquivos) saem do índice do Git. As cópias locais continuam na máquina de quem desenvolve.
- `.gitignore` passa a ignorar as três pastas inteiras, no lugar das regras parciais de hoje.
- `AGENTS.md` deixa de citar `.impeccable/config.json` como fonte da direção visual e diz que as skills do OpenSpec são locais, geradas com `openspec update`.
- As 3 maquetes que o `DESIGN.md` usa como referência (Início B, saída longa e avisos no celular) passam de `.impeccable/mocks/` para `docs/design/`, e o `DESIGN.md` deixa de apontar para `.impeccable/build/spec.json`.

## Capabilities

### New Capabilities

Nenhuma. A mudança é só de ferramentas e documentação (`skip_specs: true`).

### Modified Capabilities

Nenhuma.

## Impact

- Regras do AGENTS.md afetadas: "Project Structure & Module Organization" (`PRODUCT.md` e `DESIGN.md` passam a ser as únicas fontes da direção visual) e "OpenSpec workflow" (onde ficam as skills).
- Reverte a decisão 8 de `clean-up-documentation` (13/11/2026), que versionou as skills do OpenSpec.
- Arquivos: `.gitignore`, `AGENTS.md`, `DESIGN.md`, `docs/design/` e as três pastas.
- Código, API, banco, migrações, Compose, testes e CI: nada muda. `frontend/e2e/visual-review.spec.ts` continua gravando capturas em `.impeccable/reviews/`, pasta que já era ignorada.

## Fora do escopo

- Reescrever mensagens de commit antigas.
- Renomear ou remover `AGENTS.md`, que reúne as regras do repositório.
- Mudar o `.dockerignore`.
