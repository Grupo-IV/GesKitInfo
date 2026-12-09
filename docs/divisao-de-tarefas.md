# Divisão de Tarefas — Etapa 2 (GUI)

Grupo 4 · Engenharia Informática · ISPTEC. Divisão **por funcionalidade**, com **uma branch
por funcionalidade** e integração posterior em `develop` (merge, rebase, cherry-pick).

| Membro | Funcionalidades | Branches |
|---|---|---|
| **Carlos Tchípia** | Core (tema, componentes, routing, shells); Dados simulados (modelos, seed, repositórios); Auth F1/F2; Perfil e painel de simulação; Locais F8; Lembretes F4 (X1/X1t); Erros X3 | `feature/core-ui`, `feature/dados-mock`, `feature/auth-perfil`, `feature/locais`, `feature/lembretes` |
| **José Tala** | Levantamento do solicitante F3 (S1–S5, C1a); Técnico: compor/registar pedido F3 (T1–T4m, C1c, S3c); Recepção (C1b, T5, T6, S3t/S4t) | `feature/levantamento`, `feature/tecnico-pedido`, `feature/recepcao` |
| **Emanuel dos Santos** | Histórico e detalhe F6/F7 (S6, S6t, S7); Devolução (S8, S11); Repasse F5 (S9–S13, C1a-rep, S2r, S5r); Roteamento de retransmissão (R1–R4s) | `feature/pedidos`, `feature/repasse`, `feature/ajuda-retransmissao` |

O grupo tem **3 integrantes**. `feature/core-ui` e `feature/dados-mock` são a base partilhada
e integram-se primeiro, porque todas as outras branches dependem delas.

## Estratégia de integração

- **merge:** cada `feature/*` entra em `develop` com `git merge --no-ff`.
- **rebase:** `feature/pedidos` é rebaseada sobre o `develop` actualizado antes do merge.
- **cherry-pick:** uma correcção num componente partilhado (`core/widgets`) é aplicada com
  `git cherry-pick -x` a outra branch ainda não integrada.
- Fecho: `develop` → `main` com `--no-ff` e tag anotada `v0.2-gui`.
