# Guia do Projecto — GesKitInfo (Kotlin + Jetpack Compose)

Este guia explica **como a aplicação está organizada e como os fluxos funcionam**, do arranque
até cada funcionalidade (F1–F8 e a funcionalidade avançada de Ajuda). Lê-se de cima para baixo:
primeiro a arquitectura, depois a navegação, depois os fluxos, e no fim um guião de demonstração
e receitas para alterar o código.

Todos os caminhos de código são relativos a `android/app/src/main/kotlin/ao/isptec/geskitinfo/`.

---

## 1. Visão geral em 30 segundos

- **Uma única actividade** (`MainActivity`) desenha toda a interface em **Jetpack Compose**.
- Há **dois perfis**: **Solicitante** (funcionário que levanta equipamentos) e **Técnico DTI**
  (quem regista pedidos e recebe devoluções). Um solicitante pode também ser **Ajudador**.
- Na Etapa 2 **não há servidor**: os dados vivem numa base de dados em memória
  (`MockDatabase`) e os serviços de hardware (GPS, câmara, Wi-Fi Direct) são simulados.
- As telas **nunca tocam na base de dados**: falam com **interfaces de repositórios**. Trocar
  os mocks pelo servidor real (Etapas 3–5) não obriga a mexer nas telas.

```
 ┌──────────────────────── Telas (features/…) ────────────────────────┐
 │  LoginScreen · InicioSolicitanteScreen · DetalhePedidoScreen · …    │
 └───────┬──────────────────────┬───────────────────────┬──────────────┘
         │ lê/escreve           │ navega                │ lê sessão/simulação
         ▼                      ▼                       ▼
  Repositórios (interfaces)   Navigator + AppRoute    AppState
  data/repositories/          core/navigation/         state/
         │ implementados por
         ▼
  Mock*Repository  ──►  MockDatabase (em memória, semeada por MockSeed)
  data/repositories_mock/     data/mock/

  Serviços (interfaces) services/Services.kt ──► Fake*Service (services/FakeServices.kt)
```

---

## 2. Onde está cada coisa

| Pasta | O que contém |
|---|---|
| `MainActivity.kt`, `GesKitInfoApp.kt` | Arranque: tema, estado global, navegador, SnackBar |
| `core/theme/` | Cores (`AppColors`), tipografia (`AppType`, fontes em `res/font`), raios e espaçamentos, `GesKitInfoTheme` |
| `core/ui/` | Componentes reutilizáveis `Gk*` (botões, cartões, cabeçalho, banners, chips, QR, moldura de leitura, timeline…) e o carregamento assíncrono (`rememberLoad` / `LoadContent`) |
| `core/navigation/` | Rotas tipadas (`AppRoute`), o navegador (`Navigator`), o desenho da tela do topo (`AppNavHost`) e o mapa rota → tela (`AppRouter`) |
| `core/di/` | `ServiceLocator` e `registerMocks()` — onde se escolhe mock ou real |
| `core/utils/` | Relógio fixo (`AppClock`), datas em PT (`DatePt`), `GkResult`, validadores |
| `data/models/` | Modelos de domínio (`LoanRequest`, `Equipment`, `Transfer`, `HelpDelegation`, …) |
| `data/repositories/` | Interfaces dos repositórios (contrato com o "servidor") |
| `data/repositories_mock/`, `data/mock/` | Implementação simulada + dados de origem |
| `services/` | Interfaces de hardware/rede, implementações fake e o `UiMessenger` (SnackBar) |
| `state/` | `AppState`: sessão actual e flags do painel de simulação |
| `features/<módulo>/` | As telas, agrupadas por funcionalidade |

Os testes estão em `android/app/src/test/kotlin/…/MockRepositoriesTest.kt`.

---

## 3. O que acontece quando a app arranca

1. **`MainActivity.onCreate`** activa o modo *edge-to-edge* e chama `setContent { GesKitInfoApp() }`.
2. **`GesKitInfoApp`** (raiz):
   - cria o `AppState` (sessão vazia, local simulado = DTI, online);
   - chama **`registerMocks(state, messenger)`** — regista no `ServiceLocator` um
     `MockDatabase` novo e todos os repositórios/serviços simulados;
   - cria o **`Navigator(AppRoute.Login)`** — a pilha começa no login;
   - fornece `AppState`, `Navigator` e `UiMessenger` à árvore por *CompositionLocals*
     (`LocalAppState`, `LocalNavigator`, `LocalMessenger`);
   - desenha o `AppNavHost` e, por cima, a SnackBar global.
3. **`AppNavHost`** desenha **apenas a tela do topo da pilha**, com animação, e liga o botão
   "voltar" do sistema a `navigator.pop()`.
4. **`RouteContent`** (`AppRouter.kt`) traduz a rota em tela, com um `when` exaustivo: uma rota
   nova sem tela **não compila**.

Ao fazer login, `enterSession()` (`features/auth/AuthFlow.kt`) preenche o `AppState` e faz
`navigator.resetTo(shell)` — a pilha passa a ter só o shell do perfil (o login sai da pilha).

---

## 4. Navegação

### 4.1 Rotas tipadas — `AppRoute`

Cada tela é uma classe em `core/navigation/AppRoute.kt`, com os argumentos de que precisa e
o seu **código do protótipo** (`code`):

```kotlin
data class DetalhePedido(val requestId: String) : AppRoute { override val code = "S7" }
data class Scan(val mode: ScanMode, val demoCode: String? = null) : AppRoute { … }
```

As **variantes** do protótipo (S7-0119, S8-0121…) não são telas novas: são a mesma rota com
argumentos diferentes (decisão D6).

### 4.2 Operações do `Navigator`

| Operação | Para quê | Exemplo |
|---|---|---|
| `push(rota)` | Abrir uma tela por cima | Início → Detalhe do pedido |
| `pop(resultado?)` | Voltar (opcionalmente devolvendo um valor) | Leitura de equipamento devolve `"EQ-0412"` |
| `pushForResult(rota) { r -> }` | Abrir e receber o valor quando fechar | Compor pedido → Ler equipamento |
| `replace(rota)` | Trocar a tela actual (não fica no "voltar") | Leitura → Confirmar levantamento |
| `resetTo(rota)` | Limpar a pilha | Login / Logout |
| `backToShell(shell)` | Voltar ao Início **sem** empilhar outro shell | "Concluir" nas telas de sucesso |
| `backToShellAndPush(shell, rota)` | Voltar ao Início e abrir algo | "Ver os meus pedidos" |

Regra prática usada nas telas:
- **Ecrã intermédio** (leitura de código, escolher modo de repasse) → `replace`, para o "voltar"
  não regressar a um passo já consumido.
- **Ecrã de sucesso** → `backToShell` / `backToShellAndPush`.

### 4.3 Shells e separadores

Depois do login, a raiz é um **shell** (`features/shell/Shells.kt`) com uma barra flutuante:

| Solicitante | Técnico DTI |
|---|---|
| Início · Pedidos · **[ler código]** · Alertas · Perfil | Início · Pedidos · **[+ novo pedido]** · Locais · Perfil |

Os separadores **não são rotas**: são estado interno do shell (`index`). "Ver todos", o sino e o
avatar no Início mudam de separador através de `selectTab(...)`.
As páginas dentro do shell usam `reserveBottomSpace = true` para a barra não tapar conteúdo nem
rodapés.

### 4.4 Duas consequências importantes do desenho

- **Só a tela do topo está composta.** Ao voltar a uma tela, ela volta a ser composta e **os
  dados são recarregados** automaticamente (`rememberLoad`). Não é preciso "refresh" manual
  depois de devolver, repassar, etc.
- O estado com `rememberSaveable` (campos de formulário, filtros, separador activo) **é
  preservado** enquanto a tela estiver na pilha. Para objectos que têm de sobreviver a abrir
  outra tela por cima (ex.: a lista de equipamentos em "Compor pedido"), usa-se
  **`rememberRetained(key) { … }`** — guarda o objecto na própria entrada da pilha.

---

## 5. Anatomia de uma tela

Todas as telas seguem o mesmo padrão. Exemplo simplificado de **S8 · Devolver**
(`features/returns/ReturnScreens.kt`):

```kotlin
@Composable
fun DevolverScreen(requestId: String) {
    val nav = LocalNavigator.current                         // 1. dependências da UI
    val scope = rememberCoroutineScope()
    val repo = remember { sl<RequestRepository>() }          // 2. repositório (interface)
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val load by rememberLoad(requestId) {                    // 3. carregar dados
        repo.byId(requestId).getOrThrow()
    }

    GkScreenScaffold(header = { GkHeader("Devolver", "Apresente o código ao DTI") }) {
        LoadContent(load) { r ->                             // 4. a carregar / erro / pronto
            QrCodeView(data = r.code)
            error?.let { GkBanner(message = it, tone = GkBannerTone.DANGER) }
            GkButton("Simular recepção pelo DTI", onClick = {
                busy = true
                scope.launch {                               // 5. acção assíncrona
                    repo.receiveReturn(r.id, r.technicianName).fold(
                        ok = { nav.replace(AppRoute.DevolucaoRegistada(r.id)) },  // 6. navegar
                        err = { error = it },                                     //    ou mostrar erro
                    )
                    busy = false
                }
            })
        }
    }
}
```

Pontos a reter:
- **`rememberLoad`** substitui o `FutureBuilder`; **`LoadContent`** mostra o indicador, o
  conteúdo, ou uma mensagem de erro com botão "Voltar" (em vez de rebentar).
- Os repositórios devolvem **`GkResult`** (`Ok(valor)` / `Err(mensagem)`). Fluxos esperados
  (pedido já devolvido, código inválido…) **não são excepções**: são `Err` com uma mensagem que a
  tela mostra num `GkBanner`.
- O "servidor" simulado demora ~400 ms (`serverDelay()`), para se ver o estado de carregamento.

---

## 6. Estado global e painel de simulação

`state/AppState.kt` guarda **só dados primitivos** da sessão (nome, iniciais, email,
departamento, perfil, ID de sessão) e as flags de simulação:

| Flag | Onde se muda | O que afecta |
|---|---|---|
| `simLocation` (DTI / Sala dos Professores / Fora do ISPTEC) | Perfil → Simulação | "Local detectado" no Início, cartão "Está no DTI", lembretes F4, avisos de entrega presencial |
| `online` | Perfil → Simulação | Repasse online bloqueado quando offline; tela X3 |
| `sessionExpired` | Perfil → "Forçar sessão expirada" | Tela X3 obriga a iniciar sessão |

As propriedades usam `mutableStateOf`: qualquer tela que as leia **actualiza-se sozinha** quando
mudam. "Repor dados de origem" chama `MockDatabase.reset()`.

O **"agora" é fixo** em 08 Dez 2026 às 11:00 (`AppClock`, decisão D5): assim o #0119 aparece sempre
ATRASADA e o #0123 NORMAL, independentemente da data do dispositivo.

---

## 7. O modelo de dados e os estados

### 7.1 Pedido (`LoanRequest`)

```
                registerNew (T2)            confirmPickup (S2 / T3)
   [registado, pickedUp=false] ─────────────► PENDENTE ──────────────► receiveReturn ──► DEVOLVIDO
                                                 │
                                                 │ confirmTransfer (repasse F5)
                                                 ▼
                                             REPASSADO ──────────────► receiveReturn ──► ARQUIVADO
```

- **`responsible`** = quem tem os equipamentos agora (`ownerName`, ou o solicitante se não houve
  repasse). As acções no detalhe dependem de **ser o responsável**.
- **`isActive`** = PENDENTE ou REPASSADO.
- **Entrega NORMAL / ATRASADA** é calculada (`deliveryStatusAt(agora)`) a partir do prazo `dueAt`.
- **`events`** é o rastreio (F7) mostrado na timeline do detalhe.
- **`problems`** são os problemas relatados (S4).

### 7.2 Ajuda (`HelpDelegation`)

```
 delegate (R1) ──► PENDENTE ──accept (R0)──► ACEITE ──deliverToDti (R3)──────► ENTREGUE_DTI   (pedido → DEVOLVIDO/ARQUIVADO)
                      │                        └──returnToSolicitante (R3s)──► DEVOLVIDO_SOLICITANTE
                      └──decline (R0)──► RECUSADA  (o lugar de Ajudador fica livre)
```

Regras: **no máximo 1 Ajudador activo** (PENDENTE ou ACEITE) por pedido; com ajuda activa o
pedido **não pode ser repassado**; a responsabilidade continua sempre do solicitante.

### 7.3 Repasse (`Transfer`)

O código é `RP-<id do pedido>` (ex.: `RP-0119`), fica ligado ao destinatário, data/hora e local,
e é **de uso único**: ao confirmar é consumido; pode ser cancelado antes.

### 7.4 Dados de origem (`MockSeed`)

| Pedido | Situação inicial | Serve para demonstrar |
|---|---|---|
| #0123 | Ana, PENDENTE, NORMAL | Devolver, repassar, pedir ajuda |
| #0119 | Ana, PENDENTE, **ATRASADA** | Lembrete em atraso, variantes -0119 |
| #0121 | Manuel em nome próprio, PENDENTE | Técnico a devolver/repassar o seu pedido |
| #0120 | Mariana, PENDENTE, **pediu ajuda ao Carlos** | Painel do Ajudador |
| #0112 | Ana → Carlos, REPASSADO | Detalhe de pedido repassado |
| #0104 / #0087 | DEVOLVIDO | Histórico |
| #0098 | ARQUIVADO | Repassado e já devolvido |

Os pedidos novos recebem #0124, #0125, …

---

## 8. Os fluxos, um a um

Cada passo indica o **código da tela** (protótipo) e o ficheiro em `features/`.

### 8.1 Acesso — F1, F2 (`auth/`)

1. **A1 · Login** — email + palavra-passe, ou **"Entrar como…"** (contas de demonstração).
2. **A2 · Registo** — email `@isptec.co.ao`, departamento, palavra-passe forte (≥ 8, letras e
   números). O perfil é atribuído pelo "servidor" (sempre Solicitante no mock).
3. **A3 · Google** — escolher uma conta do dispositivo (simulado).
4. Sucesso → `enterSession` → shell do perfil.

### 8.2 Registar e levantar um pedido — F3 (técnico + solicitante)

**Lado do técnico** (`technician_order/`):

1. **T1 · Início** → "Registar pedido" (ou botão **+**) → **T2 · Compor pedido**.
2. Escolher o **solicitante** e "+ Ler equipamento" → **C1c · Ler equipamento** (`scan/`). A leitura
   devolve o código a T2 por `pushForResult`; T2 adiciona-o (ignora repetidos).
3. "Registar levantamento" → cria o pedido (ex.: #0124) → **T3 · Pedido registado** com o QR.
4. Em T3 o técnico pode:
   - **"Adicionar mais equipamentos"** → volta a T2 *com os itens* e o botão passa a
     "Actualizar pedido #0124" (não cria outro pedido);
   - **"Levantar em nome próprio"** → **T4m · Comprovativo (em nome próprio)**;
   - **"Simular: solicitante confirmou"** → **T4 · Comprovativo**;
   - **"Verificar estado"** → recarrega; se o solicitante já confirmou noutra conta, mostra "Ver comprovativo".
5. "Concluir" → volta ao Início do técnico.
6. **Editar mais tarde**: enquanto o pedido não for levantado, Início → pedido → **S7** →
   "Editar pedido" reabre **T2** com os equipamentos do pedido (o solicitante não muda).

**Lado do solicitante** (`scan/`, `pickup/`):

1. Botão central **[ler código]** → **C1a · Ler código do pedido**. "Simular leitura" escolhe o
   pedido ainda por levantar do utilizador (ou introduz-se o número à mão).
2. A leitura **valida**: pedido inexistente, já levantado, de outra pessoa ou já encerrado → mensagem
   de erro, sem avançar.
3. **S2 · Confirmar levantamento** — lista de equipamentos; tocar num abre **S3 · Detalhe** e daí
   **S4 · Relatar problema**.
4. "Confirmar levantamento" → **S5 · Levantamento concluído**.

### 8.3 Pedidos, detalhe e rastreio — F6, F7 (`requests/`)

- **S6 · Meus pedidos** (separador "Pedidos") — filtros Todos / Pendentes / Repassados / Devolvidos;
  chips de estado e de entrega.
- **S7 · Detalhe do pedido** — dados, equipamentos, problemas, **timeline de rastreio**, banner da
  ajuda (se houver) e as **acções possíveis** conforme quem está a ver:

| Quem vê | Acções |
|---|---|
| Responsável actual (solicitante ou técnico em nome próprio) | Devolver · Repassar · Pedir ajuda / Ver pedido de ajuda |
| Técnico, pedido ainda por levantar | Editar pedido |
| Técnico, pedido de outra pessoa já levantado | Receber equipamento |
| Solicitante original de um pedido repassado | Só consulta (banner "a responsabilidade é agora de …") |
| Pedido encerrado | Só consulta |

### 8.4 Devolução e recepção

- **Solicitante**: S7 → "Devolver" → **S8 · Devolver** (QR do pedido; aviso se não está no DTI) →
  "Simular recepção pelo DTI" → **S11 · Devolução registada** (`returns/`).
- **Técnico**: Início → "Receber" → **C1b · Receber equipamento** → **T5 · Conferir devolução**
  (NORMAL/ATRASADA; tocar num equipamento permite relatar problema — S3t/S4t) → "Registar
  recepção" → **T6 · Recepção concluída** (`reception/`).
- Pedido PENDENTE passa a **DEVOLVIDO**; REPASSADO passa a **ARQUIVADO**. Uma ajuda em curso fica
  encerrada automaticamente.

### 8.5 Repasse — F5 (`transfer/`)

**Quem passa (Passante):**

1. S7 → "Repassar" → **S9 · Repassar**: escolher **modo** (online/offline) e **destinatário**.
   Online sem rede → erro, sugere offline.
2. Online → **S10on · Código de repasse**. Offline → **S12 · Wi-Fi Direct** (descoberta de
   dispositivos simulada) → escolher o colega → **S10off**.
3. Em S10: "Simular: destinatário confirmou" → **S13 · Repasse concluído**; "Manter código e
   voltar" (para o destinatário o ler noutra conta); ou "Cancelar repasse".

**Quem recebe (destinatário, na sua conta):**

1. Início → "Receber repasse" → **C1a-rep · Ler código de repasse** (`RP-0119`).
   A leitura recusa códigos inexistentes, gerados pelo próprio, ou destinados a outra pessoa.
2. **S2r · Confirmar repasse** → **S5r · Repasse recebido**. O pedido fica REPASSADO e o
   destinatário passa a ser o responsável.

### 8.6 Ajuda / roteamento de retransmissão — avançada (`help_routing/`)

**Quem pede (solicitante):**

1. S7 → "Pedir ajuda para devolver" → **R1 · Pedir ajuda**: escolher o colega → "Pedir ajuda".
2. R1 passa a mostrar o **estado** do pedido de ajuda (AGUARDA ACEITAÇÃO). Para demonstrar num
   só dispositivo há "Simular: Ajudador aceitou".

**Quem ajuda (Ajudador) — a tela nova R0:**

1. **R0 · Painel do Ajudador** — abre-se por "Ajudar" no Início (com contador), pelo cartão
   "Painel do Ajudador" ou pelo Perfil. Mostra contadores e três grupos: **Por aceitar**,
   **Em curso**, **Histórico**.
2. **Aceitar** → **R2 · Ajuda recebida**. **Recusar** (com confirmação) → o solicitante pode
   pedir a outro colega.
3. Em R2 escolher:
   - "Entregar ao DTI" → **R3 · Entrega em nome** → **R4 · Ajuda concluída** (pedido DEVOLVIDO);
   - "Devolver ao solicitante" → **R3s** → **R4s** (os equipamentos voltam ao solicitante).
4. Todos os passos ficam na timeline do pedido.

### 8.7 Locais — F8 (`locations/`, técnico)

**L1 · Lista de locais** (separador "Locais") → **L2 · Detalhe** (eliminar, excepto o balcão do
DTI) · **L3 · Registar local** (GPS com lat/lon/raio validados, ou lista de IDs Wi-Fi/BLE).

### 8.8 Lembretes — F4 (`reminders/`)

- **X1 · Lembretes** (separador "Alertas") mostra só os pedidos **activos de que o utilizador é
  responsável**. Dentro do ISPTEC aparecem todos; **fora do ISPTEC só os ATRASADA** (com indicação
  de email).
- Ao **chegar ao DTI** (mudar o local no painel de simulação) o Início mostra uma notificação
  simulada "Está no DTI: tem N pedido(s) por devolver" — uma vez por mudança de local.

### 8.9 Erros globais — X3 (`errors/`)

Mostra "Sessão expirada", "Sem ligação" e "Dados em cache" conforme as flags. Com a sessão
expirada a única saída é "Iniciar sessão".

---

## 9. Guião de demonstração (≈ 10 minutos)

1. **Ana** ("Entrar como…" → Solicitante). Início: local DTI, lembrete F4, #0119 ATRASADA.
2. Tocar no #0123 → ver rastreio → **Pedir ajuda** a **Carlos Silva** → "Simular: Ajudador
   aceitou" → Entregar ao DTI → Simular recepção → R4.
3. #0119 → **Repassar** → Online → **Mariana Lopes** → Gerar código → "Simular: destinatário
   confirmou" → S13.
4. Perfil → Simulação → **Fora do ISPTEC** → Alertas: só aparecem lembretes ATRASADA.
   Desligar a rede e tentar um repasse online → erro. Voltar a pôr DTI e online.
5. Terminar sessão → **Carlos**. Início mostra "Painel do Ajudador — 1 pedido".
   **Ajudar** → aceitar o pedido da Mariana (#0120) → R2 → Devolver ao solicitante → R4s.
6. Terminar sessão → **Manuel** (técnico). **+** → ler 2 equipamentos → Registar →
   T3 → "Adicionar mais equipamentos" → ler outro → Actualizar → "Simular: solicitante confirmou" → T4.
7. Início do técnico → **Receber** → Simular leitura (#0123 já devolvido → mensagem de erro) →
   escrever `0121` → T5 → Registar recepção → T6.
8. Separador **Locais** → Registar local (testar validações) → ver detalhe → eliminar.
9. Perfil → **Repor dados de origem** para recomeçar.

---

## 10. Receitas para alterar o código

### Acrescentar uma tela nova

1. Criar a rota em `core/navigation/AppRoute.kt` (com `code` do protótipo e argumentos).
2. Escrever o `@Composable` em `features/<módulo>/`, seguindo a anatomia da secção 5
   (`GkScreenScaffold` + `GkHeader` + `rememberLoad`/`LoadContent`).
3. Ligar a rota no `when` de `core/navigation/AppRouter.kt` (o compilador avisa se faltar).
4. Navegar para ela com `nav.push(AppRoute.MinhaTela(...))`.
5. Acrescentar a linha em `docs/mapa-de-telas.md`.

### Acrescentar uma operação de dados

1. Declarar o método na interface em `data/repositories/Repositories.kt` (`suspend`, devolve `GkResult`).
2. Implementá-lo no `Mock*Repository` correspondente, **com as validações de negócio** (é lá que
   vivem as regras, não nas telas).
3. Acrescentar um teste em `MockRepositoriesTest.kt`.

### Passar aos serviços reais (Etapas 3–5)

Escrever, por exemplo, `HttpRequestRepository : RequestRepository` e trocar **apenas** o registo
em `core/di/ServiceLocator.kt` → `registerMocks()`. O mesmo para `LocationService` (GPS/Wi-Fi),
`ScannerService` (câmara), `P2pService` (Wi-Fi Direct) e `NotificationService` (notificações push).

### Mudar o aspecto

Cores em `core/theme/AppColors.kt`, tipografia em `AppType.kt`, componentes em `core/ui/`.
As telas não devem usar cores ou tamanhos "mágicos".

---

## 11. Armadilhas conhecidas

- **`LaunchedEffect(chave)`**: mudar a própria chave dentro do efeito **cancela-o** a meio.
  Ex.: em "Compor pedido", `scannedCode` só é limpo **depois** de processar o código.
- **Corrotinas e navegação**: depois de `nav.replace`/`pop` a tela actual sai de composição;
  não contar com o `rememberCoroutineScope` dela para trabalho posterior. Para passar dados à tela
  anterior use `pushForResult` + estado retido (`rememberRetained`).
- **Dados mock** reiniciam a cada arranque da app (e com "Repor dados de origem").
- O relógio é fixo (`AppClock`): todos os eventos novos ficam com 08 Dez 2026 • 11:00.

---

## 12. Testes

```bash
cd android
./gradlew testDebugUnitTest
```

`MockRepositoriesTest` cobre as regras de que as telas dependem: login, levantamento único,
recepção que arquiva repassados, código de repasse de uso único, um só Ajudador activo,
aceitar → entregar, recusa que liberta o lugar, e bloqueio de repasse com ajuda em curso.
