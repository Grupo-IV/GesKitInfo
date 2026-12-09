# GesKitInfo

Gestão de Empréstimo de Equipamentos Informáticos — DTI/ISPTEC.
Aplicação móvel Android (Flutter/Dart). **Etapa 2: Implementação da GUI.**

> Projecto de Aplicações Móveis · Engenharia Informática · ISPTEC · Grupo 4.

Esta etapa implementa **toda a GUI e a navegação**, com dados simulados (mock). Rede,
servidor, GPS, QR, Wi-Fi Direct e notificações reais ficam para as Etapas 3–5.

## Documentação

- [docs/mapa-de-telas.md](docs/mapa-de-telas.md) — checklist tela ↔ rota ↔ ficheiro Dart.
- [docs/decisoes-de-implementacao.md](docs/decisoes-de-implementacao.md) — opções de desenho/implementação.
- [docs/divisao-de-tarefas.md](docs/divisao-de-tarefas.md) — divisão por funcionalidade e branches.

## Como correr

```bash
flutter pub get
flutter run       # emulador Android (API 29+)
flutter analyze
flutter test
```

Mais instruções (contas de demonstração, painel de simulação, estrutura) serão acrescentadas
ao concluir a GUI.
