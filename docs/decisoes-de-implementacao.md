# Decisões de Implementação — GesKitInfo

Registo das decisões de desenho e de implementação adoptadas pelo Grupo 4. Serve de
base para o relatório da Etapa 2 (Apresentação da GUI, 08/12/2026).

## D1 · Tecnologia: Flutter/Dart

O enunciado indica Java/Kotlin, mas o docente autorizou o grupo a escolher a tecnologia.
O grupo escolheu **Flutter (Dart 3)** por permitir converter o protótipo de alta fidelidade
com precisão, manter uma arquitectura modular e correr no emulador Android nativo exigido.

- **Visual manda o protótipo**; **regra de negócio manda o enunciado.** Quando divergem,
  regista-se aqui a decisão.
- Alvo: **Android** (emulador Pixel, API 29+). Package `ao.isptec.geskitinfo`, nome visível **GesKitInfo**.

## D2 · Apenas o SDK do Flutter (sem bibliotecas de terceiros)

O enunciado exige aprovação do docente para bibliotecas de terceiros. Para não depender disso:

- **Navegação:** `Navigator` + `onGenerateRoute` com rotas nomeadas e argumentos tipados (sem `go_router`).
- **Estado:** `ChangeNotifier` + `InheritedNotifier`/`ListenableBuilder` (sem `provider`/`riverpod`/`bloc`).
- **Ícones:** `Icons` do Material (variantes *outlined/rounded*), escolhendo o mais próximo de cada ícone do protótipo.
- **Logo "Ciclo" e QR:** desenhados com `CustomPainter` (sem `flutter_svg`/`qr_flutter`).
- Removida a dependência `cupertino_icons` que o `flutter create` adiciona por omissão, para
  cumprir o critério "só o SDK do Flutter e os assets de fontes".

## D3 · Etapa 2 é só GUI — rede e hardware simulados

Conforme o âmbito da Etapa 2, **não se trata da rede**. Servidor, beacons, GPS, QR real,
Wi-Fi Direct, notificações e email são **simulados** por serviços *fake* atrás de interfaces
limpas. A troca pela implementação real (Etapas 3–5) deve exigir apenas substituir a
implementação dos repositórios/serviços, não as telas.

## D4 · Materiais de referência fora do repositório

Os materiais de design (protótipo HTML, capturas Stitch e enunciado) residem em
`C:\Users\hp i7\Documents\EINF_4_ano\APLM\prototipo-GesKitInfo` e **não são versionados**
neste repositório (são pesados e externos ao código). O `docs/mapa-de-telas.md` serve de
ponte entre cada tela do protótipo e o ficheiro Dart correspondente.

## D5 · "Agora" simulado e fixo

O estado de entrega (NORMAL/ATRASADA) é calculado a partir de um instante "agora" **fixo
em 08 Dez 2026**, para que o pedido #0119 apareça sempre ATRASADA na demonstração, de forma
determinística e independente da data real do dispositivo.

## D6 · Variantes do protótipo = mesma tela, dados diferentes

As variantes (`S7-0119`, `S8-0121`, `T5-0119`, etc.) não são telas duplicadas. São a mesma
tela alimentada por dados diferentes, com o id do pedido/equipamento passado como argumento
de rota. Isto mantém a modularidade e reduz a duplicação.
