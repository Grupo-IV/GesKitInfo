# GesKitInfo

Gestão de Empréstimo de Equipamentos Informáticos — DTI/ISPTEC.
Aplicação móvel Android nativa em **Kotlin + Jetpack Compose**. **Etapa 2: Implementação da GUI.**

> Projecto de Aplicações Móveis · Engenharia Informática · ISPTEC · Grupo 4.

A app tem **toda a GUI e a navegação** e já trabalha com o servidor central. A localização, a
câmara, o Wi-Fi Direct e as notificações ainda são simulados.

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

Contas, pedidos, devoluções, histórico, locais, repasse online e ajuda usam o servidor. Ainda não:

- a posição enviada ao servidor é a escolhida em **Perfil → Simulação** (#42);
- os códigos escrevem-se à mão, sem câmara (#43);
- o repasse offline só existe no modo simulado, até haver Wi-Fi Direct (#27).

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

#### Entrar com Google

Precisa de um projecto na [Google Cloud](https://console.cloud.google.com/apis/credentials) com dois IDs de cliente OAuth:

1. **Android**: pacote `ao.isptec.geskitinfo` e o SHA-1 da chave que assina a app (`./gradlew signingReport`).
   Cada computador tem a sua chave de debug, por isso cada SHA-1 precisa de um ID de cliente.
2. **Aplicação Web**: é este ID que a app e o servidor usam, e tem de ser o mesmo nos dois.

```bash
./gradlew installDebug -Pgeskitinfo.google=ID_WEB        # em android/, com as outras opções
./gradlew bootRun --args='--spring.profiles.active=demo --geskitinfo.google-client-id=ID_WEB'   # em servidor/
```

O dispositivo precisa dos serviços Google Play e de uma conta `@isptec.co.ao`; as outras são recusadas.
Sem ID configurado, o botão mostra um aviso e o acesso com palavra-passe continua a funcionar.

Os testes dos fluxos completos precisam do servidor acabado de arrancar no perfil `demo`; sem a variável, são ignorados:

```bash
GESKITINFO_SERVIDOR=http://localhost:8080 ./gradlew testDebugUnitTest
```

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
