# Tasks

## 1. Pastas fora do índice

- [ ] 1.1 Tirar do índice com `git rm -r --cached .agents .claude/skills .impeccable` e trocar no `.gitignore` as regras parciais pelas pastas `/.agents/`, `/.claude/` e `/.impeccable/` (decisão D1). Verificar: `git ls-files .agents .claude .impeccable` não lista nada, `git status --porcelain --ignored .agents .claude .impeccable` marca as três como ignoradas, e as cópias locais continuam na máquina.

## 2. Documentação

- [ ] 2.1 Em `AGENTS.md`, tirar `.impeccable/config.json` das fontes da direção visual e dizer que as skills do OpenSpec são locais, geradas com `openspec update` (decisão D2). Verificar: `git grep -n -E '\.agents|\.claude|\.impeccable' -- AGENTS.md` só acha a frase das skills locais.
- [ ] 2.2 Copiar `inicio-b.png`, `saida-detalhe.png` e `avisos-mobile.png` para `docs/design/`, apontar os links do `DESIGN.md` para lá e trocar o caminho `.impeccable/build/spec.json` pela medida a partir do canvas (decisão D3). Verificar: os 3 links do `DESIGN.md` abrem arquivos versionados e `git grep -n '\.impeccable' -- '*.md' ':!openspec'` só acha a pasta de capturas ignorada, em `DESIGN.md` e `docs/OPERACAO.md`.

## 3. Validação

- [ ] 3.1 Verificar: `npx -y @fission-ai/openspec@2.0.0 validate untrack-local-tool-folders --strict` passa e `git diff --stat main` lista só as três pastas, `.gitignore`, `AGENTS.md`, `DESIGN.md`, `docs/design/` e esta change.
