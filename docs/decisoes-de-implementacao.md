# Decisões de Implementação — GesKitInfo

Registo das decisões de desenho e de implementação adoptadas pelo Grupo 4. Serve de
base para o relatório da Etapa 2 (Apresentação da GUI, 08/12/2026).

## D1 · Tecnologia: Kotlin + Jetpack Compose

A GUI é Android **nativa**, em **Kotlin** com **Jetpack Compose** (toolkit declarativo oficial
do Android), em linha com o enunciado (Java/Kotlin). A primeira versão da GUI foi feita em
Flutter/Dart e foi migrada para Kotlin/Compose mantendo a mesma arquitectura, telas, fluxos,
tema, dados simulados e regras de negócio (o histórico Flutter fica no Git).

- **Visual manda o protótipo**; **regra de negócio manda o enunciado.** Quando divergem,
  regista-se aqui a decisão.
- Alvo: **Android** (emulador Pixel, API 29+). Package `ao.isptec.geskitinfo`, nome visível **GesKitInfo**.
- Projecto Gradle em `android/` (AGP 9, Kotlin 2.3, Compose BOM 2026.04, `minSdk` 29).

## D2 · Só bibliotecas oficiais Android/Jetpack (sem bibliotecas de terceiros)

O enunciado exige aprovação do docente para bibliotecas de terceiros. Usam-se apenas as
bibliotecas oficiais da plataforma (AndroidX/Jetpack: Compose UI, Foundation, Material 3,
Material Icons, Activity Compose, Core KTX):

- **Navegação:** navegador próprio (`core/navigation/Navigator.kt`) — pilha observável de
  rotas **tipadas** (`AppRoute`), com resultado ao voltar (`pushForResult`), `replace`,
  `backToShell` e estado `rememberSaveable` preservado por tela. Equivale ao `Navigator` +
  `onGenerateRoute` da versão anterior.
- **Estado:** `AppState` com `mutableStateOf` (observável pelo Compose) fornecido por
  `CompositionLocal` (equivalente ao `AppScope`); carregamentos com `rememberLoad`
  (equivalente ao `FutureBuilder`), com estado de erro em vez de `null!`.
- **Injecção de dependências:** `ServiceLocator` simples (`core/di`), sem Hilt/Koin.
- **Ícones:** Material Icons (variantes *outlined/rounded*), o mais próximo de cada ícone do protótipo.
- **Logo "Ciclo" e QR:** desenhados com `Canvas` do Compose (sem SVG nem biblioteca de QR).
- **Fontes:** Plus Jakarta Sans, Inter (variável) e JetBrains Mono em `res/font` (licença OFL em `docs/licencas/`).

## D3 · Etapa 2 é só GUI — rede e hardware simulados

Conforme o âmbito da Etapa 2, **não se trata da rede**. Servidor, beacons, GPS, QR real,
Wi-Fi Direct, notificações e email são **simulados** por serviços *fake* atrás de interfaces
limpas. A troca pela implementação real (Etapas 3–5) deve exigir apenas substituir a
implementação dos repositórios/serviços, não as telas.

## D4 · Materiais de referência fora do repositório

Os materiais de design (protótipo HTML, capturas Stitch e enunciado) residem em
`C:\Users\hp i7\Documents\EINF_4_ano\APLM\prototipo-GesKitInfo` e **não são versionados**
neste repositório (são pesados e externos ao código). O `docs/mapa-de-telas.md` serve de
ponte entre cada tela do protótipo e o ficheiro Kotlin correspondente.

## D5 · "Agora" simulado e fixo

O estado de entrega (NORMAL/ATRASADA) é calculado a partir de um instante "agora" **fixo
em 08 Dez 2026**, para que o pedido #0119 apareça sempre ATRASADA na demonstração, de forma
determinística e independente da data real do dispositivo.

## D6 · Variantes do protótipo = mesma tela, dados diferentes

As variantes (`S7-0119`, `S8-0121`, `T5-0119`, etc.) não são telas duplicadas. São a mesma
tela alimentada por dados diferentes, com o id do pedido/equipamento passado como argumento
de rota. Isto mantém a modularidade e reduz a duplicação.

## D7 · Correcções feitas na migração para Kotlin/Compose

Erros encontrados nas telas da versão anterior e corrigidos:

- **Barra de navegação**: o botão central usava margem negativa (asserção em modo debug).
- **Telas de sucesso** ("Concluir", "Voltar ao início") empilhavam um segundo shell por cima do
  primeiro; agora voltam ao shell existente.
- **Rodapés tapados**: em "Locais" (no shell do técnico) o botão "Registar local" ficava por
  baixo da barra flutuante.
- **Leitura de código** validava pouco: era possível "levantar" outra vez um pedido já
  levantado, levantar o pedido de outra pessoa, receber um pedido já devolvido e confirmar um
  repasse inexistente. Agora cada caso mostra a mensagem certa e não altera os dados.
- **T3 · Pedido registado**: "Adicionar mais equipamentos" perdia a composição (a tela T2 tinha
  sido substituída); "Comprovativo" e "Levantar em nome próprio" não registavam o levantamento.
  Agora T2 mantém os itens, actualiza o mesmo pedido e o levantamento fica registado.
- **T2 · Compor pedido**: o solicitante estava fixo ("Ana Ramos"); passa a ser escolhido.
- **T1 · Início do técnico** só mostrava os pedidos em nome do próprio técnico; mostra os
  pedidos registados por ele no balcão.
- **S7 · Detalhe do pedido**: o técnico com pedido em nome próprio (#0121) não podia devolver/
  repassar; quem recebe um repasse também não. Agora as acções dependem de quem é o responsável.
- **X1 · Lembretes** mostravam lembretes de pedidos de outras pessoas e já devolvidos e
  ignoravam a regra "fora do ISPTEC só ATRASADA". Corrigido; o lembrete F4 ao chegar ao DTI é
  agora mostrado como notificação simulada.
- **Repasse**: o código passa a ser de uso único, pode ser cancelado, e o modo online exige ligação.
- **Perfil**: o ID de sessão era fixo (`#89A4-VALID`); agora é o da sessão real.
- **Registo (A2)**: passa a exigir email do domínio `@isptec.co.ao`, como a própria tela indica.
- Telas que usavam `MockSeed` directamente passam a usar repositórios (`UserRepository`).

## D8 · Tela do Ajudador (R0) e aceitação da ajuda

O fluxo de ajuda não tinha uma tela para quem **recebe** o pedido. Foi criada a
**R0 · Painel do Ajudador** (`features/help_routing/PainelAjudadorScreen.kt`):

- lista os pedidos de ajuda recebidos pelo utilizador, em "Por aceitar", "Em curso" e "Histórico";
- o Ajudador **aceita** ou **recusa** (com confirmação); ao aceitar segue para R2 → R3 → R4;
- acessível por "Ajudar" no Início do solicitante (com contador), por um cartão de aviso e pelo Perfil.

A delegação passa a nascer **PENDENTE** (aguarda aceitação) em vez de logo aceite. Uma recusa
liberta o lugar de Ajudador (regra "máx. 1 Ajudador activo por pedido"). Para a demonstração
num só dispositivo, R1 tem "Simular: Ajudador aceitou"; com duas contas, entra-se como
**Carlos Silva**, que já tem um pedido de ajuda da Mariana (#0120) por aceitar.

## D9 · Cliente do servidor atrás dos mesmos repositórios

Como previsto em D3, os repositórios `Remote*` (`data/remote/`) substituem os *mock* no `ServiceLocator`
quando há `SERVIDOR_URL`. Sem URL, a app continua toda simulada, com o "agora" fixo de D5.

- **Versão do pedido:** a app envia a última versão que mostrou. Se o técnico mudar o pedido entretanto,
  o servidor recusa (`PEDIDO_ALTERADO`) e a tela mostra a lista nova antes de se confirmar outra vez.
- **Antes do levantamento** o solicitante só vê o pedido pelo código; a app guarda essa leitura apenas
  para a sessão que a fez.
- **Esperas:** o técnico sabe do levantamento por *long polling* (M12); a devolução, o repasse e a
  ajuda são consultados de 3 em 3 segundos.
- **Entrega pelo Ajudador:** é o técnico quem a regista, ao ler o código do pedido (M15b).
- Os botões "Simular…" só aparecem no modo simulado.

## D10 · Entrar com Google pelo Credential Manager

O enunciado prevê o Google Credential Manager no registo (F1). A app usa `androidx.credentials` e a
biblioteca `googleid`, da Google: são a única excepção a D2.

- **A app não decide nada:** obtém o ID token e envia-o; o servidor verifica assinatura, destinatário,
  validade e domínio.
- **Primeiro acesso:** o servidor responde `CONTA_INEXISTENTE`, a app pede a área e regista (M3).
- **Modo simulado:** continua a lista de contas de demonstração, sem Google.
