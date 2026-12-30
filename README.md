# GesKitInfo

Gestão de Empréstimo de Equipamentos Informáticos — DTI/ISPTEC.
Aplicação móvel Android nativa em **Kotlin + Jetpack Compose**. **Etapa 2: Implementação da GUI.**

> Projecto de Aplicações Móveis · Engenharia Informática · ISPTEC · Grupo 4.

Esta etapa implementa **toda a GUI e a navegação**, com dados simulados (mock). Rede,
servidor, GPS, QR, Wi-Fi Direct e notificações reais ficam para as Etapas 3–5.

## Documentação

- [docs/guia-do-projeto.md](docs/guia-do-projeto.md) — **comece por aqui**: arquitectura, navegação e todos os fluxos explicados.
- [docs/mapa-de-telas.md](docs/mapa-de-telas.md) — checklist tela ↔ rota ↔ ficheiro Kotlin.
- [docs/decisoes-de-implementacao.md](docs/decisoes-de-implementacao.md) — opções de desenho/implementação.
- [docs/divisao-de-tarefas.md](docs/divisao-de-tarefas.md) — divisão por funcionalidade e branches.
- [servidor/README.md](servidor/README.md) — servidor central (Spring Boot): como executar e arquitectura.
- [docs/api-servidor.md](docs/api-servidor.md) — contrato da API do servidor.

## Como correr

Requisitos: Android Studio (ou JDK 17+ e Android SDK 36) e um emulador Android API 29+.

```bash
cd android
./gradlew assembleDebug          # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # instala no emulador/dispositivo ligado
./gradlew testDebugUnitTest      # testes das regras de negócio (repositórios mock)
```

### Com o servidor central

O registo, o login e o logout já usam o servidor; as outras funções continuam simuladas (issue #23).
Arranque-o antes de abrir a app (ver [servidor/README.md](servidor/README.md)):

```bash
cd servidor
./gradlew bootRun --args='--spring.profiles.active=demo'
```

| Onde corre a app | Como compilar |
|---|---|
| Emulador | `./gradlew installDebug` (usa `http://10.0.2.2:8080`) |
| Telemóvel por USB | `adb reverse tcp:8080 tcp:8080` e `./gradlew installDebug -Pgeskitinfo.servidor=http://localhost:8080` |
| Sem servidor, tudo simulado | `./gradlew installDebug -Pgeskitinfo.servidor=` |

No Android Studio: **File → Open → `android/`** e correr a configuração `app`.

## Contas de demonstração

Palavra-passe **1234** (ou "Entrar como…" no ecrã de login):

| Conta | Perfil | Para demonstrar |
|---|---|---|
| `ana.ramos@isptec.co.ao` | Solicitante | Levantamento, pedidos, devolução, repasse, pedir ajuda |
| `manuel.lopes@isptec.co.ao` | Técnico DTI | Compor/registar pedido, recepção, locais |
| `carlos.silva@isptec.co.ao` | Solicitante / Ajudador | **Painel do Ajudador** (tem um pedido de ajuda da Mariana por aceitar) e receber repasses |

O **Painel de simulação** (Perfil) muda o local detectado, liga/desliga a rede, força uma
sessão expirada e repõe os dados de origem.
