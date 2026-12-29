# Mapa de Telas — GesKitInfo (Etapa 2)

Checklist tela → rota (`AppRoute`) → ficheiro Kotlin/Compose → módulo → perfil.
Os caminhos são relativos a `android/app/src/main/kotlin/ao/isptec/geskitinfo/`. Marca `[x]` quando a tela estiver implementada e comparada com o `screen.png`.

As **variantes** (ex.: `S7-0119`) não são telas novas: são a mesma tela alimentada por dados diferentes (id passado como argumento de rota).

Total de entradas no `GK_MAP`: **83** + 1 tela nova (**R0 · Painel do Ajudador**).


## Perfil: Solicitante


### Acesso e comum (F1, F2, F4)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `Main` | A1 · Login (F2) | `AppRoute.Login` | `features/auth/LoginScreen.kt` · `LoginScreen` | auth |
| [ ] | `A2` | A2 · Registo (F1) | `AppRoute.Registo` | `features/auth/RegistoScreen.kt` · `RegistoScreen` | auth |
| [ ] | `A3` | A3 · Google Credential Manager | `AppRoute.Google` | `features/auth/GoogleCredentialScreen.kt` · `GoogleCredentialScreen` | auth |
| [ ] | `P1` | P1 · Perfil (Solicitante) | `AppRoute.Perfil (separador)` | `features/profile/PerfilScreen.kt` · `PerfilScreen` | profile |
| [ ] | `X1` | X1 · Lembretes (F4) — Solicitante | `AppRoute.Lembretes (separador Alertas)` | `features/reminders/LembretesScreen.kt` · `LembretesScreen` | reminders |
| [ ] | `X3` | X3 · Erros globais | `AppRoute.Erros` | `features/errors/ErrosScreen.kt` · `ErrosScreen` | errors |

### Levantamento de equipamento (F3)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S1` | S1 · Início solicitante | `AppRoute.SolicitanteShell` | `features/home/InicioSolicitanteScreen.kt` · `InicioSolicitanteScreen` | home |
| [ ] | `C1a` | C1a · Ler código (Levantar) | `AppRoute.Scan(LEVANTAR)` | `features/scan/ScanScreen.kt` · `ScanScreen` | scan |
| [ ] | `S2` | S2 · Confirmar levantamento | `AppRoute.ConfirmarLevantamento` | `features/pickup/PickupScreens.kt` · `ConfirmarLevantamentoScreen` | pickup |
| [ ] | `S3-0412` | S3 · Detalhe EQ-0412 | `AppRoute.DetalheEquipamento` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | pickup |
| [ ] | `S4-0412` | S4 · Relatar problema EQ-0412 | `AppRoute.RelatarProblema` | `features/pickup/PickupScreens.kt` · `RelatarProblemaScreen` | pickup |
| [ ] | `S3-0188` | S3 · Detalhe EQ-0188 | `AppRoute.DetalheEquipamento` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | pickup |
| [ ] | `S4-0188` | S4 · Relatar problema EQ-0188 | `AppRoute.RelatarProblema` | `features/pickup/PickupScreens.kt` · `RelatarProblemaScreen` | pickup |
| [ ] | `S5` | S5 · Levantamento concluído | `AppRoute.LevantamentoConcluido` | `features/pickup/PickupScreens.kt` · `LevantamentoConcluidoScreen` | pickup |

### Pedidos, detalhe e devolução (F6, F7)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S6` | S6 · Meus pedidos (F6) — Solicitante | `AppRoute.MeusPedidos` | `features/requests/RequestScreens.kt` · `MeusPedidosScreen` | requests |
| [ ] | `S7` | S7 · Detalhe do pedido #0123 (PENDENTE) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `S8` | S8 · Devolver #0123 | `AppRoute.Devolver` | `features/returns/ReturnScreens.kt` · `DevolverScreen` | return |
| [ ] | `S11` | S11 · Devolução registada #0123 | `AppRoute.DevolucaoRegistada` | `features/returns/ReturnScreens.kt` · `DevolucaoRegistadaScreen` | return |
| [ ] | `S7-0119` | S7 · Detalhe do pedido #0119 (PENDENTE) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `S7-0112` | S7 · Detalhe do pedido #0112 (REPASSADO) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `S7-0104` | S7 · Detalhe do pedido #0104 (DEVOLVIDO) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `S7-0098` | S7 · Detalhe do pedido #0098 (ARQUIVADO) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |

### Repasse de pedido (F5)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S9` | S9 · Repassar #0123 (F5) | `AppRoute.Repassar` | `features/transfer/TransferScreens.kt` · `RepassarScreen` | transfer |
| [ ] | `S12` | S12 · Wi-Fi Direct (offline) #0123 | `AppRoute.WifiDirect` | `features/transfer/TransferScreens.kt` · `WifiDirectScreen` | transfer |
| [ ] | `S10off` | S10 · Código de repasse offline #0123 | `AppRoute.CodigoRepasse(OFFLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S10on` | S10 · Código de repasse online #0123 | `AppRoute.CodigoRepasse(ONLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S13` | S13 · Repasse concluído #0123 | `AppRoute.RepasseConcluido` | `features/transfer/TransferScreens.kt` · `RepasseConcluidoScreen` | transfer |
| [ ] | `C1a-rep` | C1a · Ler código (Repasse) | `AppRoute.Scan(REPASSE)` | `features/scan/ScanScreen.kt` · `ScanScreen` | scan |
| [ ] | `S2r` | S2 · Confirmar repasse (destinatário) | `AppRoute.ConfirmarRepasse` | `features/transfer/TransferScreens.kt` · `ConfirmarRepasseScreen` | transfer |
| [ ] | `S5r` | S5r · Repasse recebido (destinatário) | `AppRoute.RepasseRecebido` | `features/transfer/TransferScreens.kt` · `RepasseRecebidoScreen` | transfer |

## Perfil: Técnico DTI


### Registo de pedido (F3)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `T1` | T1 · Início técnico DTI | `AppRoute.TecnicoShell` | `features/home/InicioTecnicoScreen.kt` · `InicioTecnicoScreen` | home |
| [ ] | `T2` | T2 · Compor pedido (F3) | `AppRoute.ComporPedido(requestId?)` | `features/technician_order/TechnicianOrderScreens.kt` · `ComporPedidoScreen` | technician_order |
| [ ] | `C1c` | C1c · Ler equipamento | `AppRoute.Scan(EQUIPAMENTO)` | `features/scan/ScanScreen.kt` · `ScanScreen` | scan |
| [ ] | `T2b` | T2 · Compor pedido (F3) — após leitura | `AppRoute.ComporPedido(requestId?)` | `features/technician_order/TechnicianOrderScreens.kt` · `ComporPedidoScreen` | technician_order |
| [ ] | `S3c-0412` | S3 · Detalhe EQ-0412 (consulta) | `AppRoute.DetalheEquipamento(consulta)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | technician_order |
| [ ] | `S3c-0188` | S3 · Detalhe EQ-0188 (consulta) | `AppRoute.DetalheEquipamento(consulta)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | technician_order |
| [ ] | `S3c-0350` | S3 · Detalhe EQ-0350 (consulta) | `AppRoute.DetalheEquipamento(consulta)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | technician_order |
| [ ] | `T3` | T3 · Pedido registado (QR) | `AppRoute.PedidoRegistado` | `features/technician_order/TechnicianOrderScreens.kt` · `PedidoRegistadoScreen` | technician_order |
| [ ] | `T4` | T4 · Comprovativo | `AppRoute.Comprovativo` | `features/technician_order/TechnicianOrderScreens.kt` · `ComprovativoScreen` | technician_order |
| [ ] | `T4m` | T4 · Comprovativo (em nome próprio) | `AppRoute.Comprovativo(emNomeProprio)` | `features/technician_order/TechnicianOrderScreens.kt` · `ComprovativoScreen` | technician_order |

### Recepção de devolução

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `C1b` | C1b · Receber equipamento | `AppRoute.Scan(RECEBER)` | `features/scan/ScanScreen.kt` · `ScanScreen` | scan |
| [ ] | `T5` | T5 · Conferir devolução #0123 (NORMAL) | `AppRoute.ConferirDevolucao` | `features/reception/ReceptionScreens.kt` · `ConferirDevolucaoScreen` | reception |
| [ ] | `S3t-0412` | S3 · Detalhe EQ-0412 | `AppRoute.DetalheEquipamento(technicianView)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | reception |
| [ ] | `S4t-0412` | S4 · Relatar problema EQ-0412 | `AppRoute.RelatarProblema(technicianView)` | `features/pickup/PickupScreens.kt` · `RelatarProblemaScreen` | reception |
| [ ] | `S3t-0188` | S3 · Detalhe EQ-0188 | `AppRoute.DetalheEquipamento(technicianView)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | reception |
| [ ] | `S4t-0188` | S4 · Relatar problema EQ-0188 | `AppRoute.RelatarProblema(technicianView)` | `features/pickup/PickupScreens.kt` · `RelatarProblemaScreen` | reception |
| [ ] | `T6` | T6 · Recepção concluída #0123 | `AppRoute.RecepcaoConcluida` | `features/reception/ReceptionScreens.kt` · `RecepcaoConcluidaScreen` | reception |
| [ ] | `T5-0119` | T5 · Conferir devolução #0119 (ATRASADA) | `AppRoute.ConferirDevolucao` | `features/reception/ReceptionScreens.kt` · `ConferirDevolucaoScreen` | reception |
| [ ] | `S3t-0301` | S3 · Detalhe EQ-0301 | `AppRoute.DetalheEquipamento(technicianView)` | `features/pickup/PickupScreens.kt` · `DetalheEquipamentoScreen` | reception |
| [ ] | `S4t-0301` | S4 · Relatar problema EQ-0301 | `AppRoute.RelatarProblema(technicianView)` | `features/pickup/PickupScreens.kt` · `RelatarProblemaScreen` | reception |
| [ ] | `T6-0119` | T6 · Recepção concluída #0119 | `AppRoute.RecepcaoConcluida` | `features/reception/ReceptionScreens.kt` · `RecepcaoConcluidaScreen` | reception |

### Locais (F8)

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `L1` | L1 · Lista de locais (F8) | `AppRoute.Locais (separador)` | `features/locations/LocationScreens.kt` · `ListaLocaisScreen` | locations |
| [ ] | `L2-dti` | L2 · Detalhe de local — DTI Central • Bloco A | `AppRoute.DetalheLocal` | `features/locations/LocationScreens.kt` · `DetalheLocalScreen` | locations |
| [ ] | `L2-sala` | L2 · Detalhe de local — Sala dos Professores | `AppRoute.DetalheLocal` | `features/locations/LocationScreens.kt` · `DetalheLocalScreen` | locations |
| [ ] | `L2-est` | L2 · Detalhe de local — Estacionamento Professores e Convidados | `AppRoute.DetalheLocal` | `features/locations/LocationScreens.kt` · `DetalheLocalScreen` | locations |
| [ ] | `L3` | L3 · Registar local (F8) | `AppRoute.RegistarLocal` | `features/locations/LocationScreens.kt` · `RegistarLocalScreen` | locations |

### Pedidos próprios e perfil do técnico

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S6t` | S6 · Meus pedidos (F6) — Técnico DTI | `AppRoute.MeusPedidos` | `features/requests/RequestScreens.kt` · `MeusPedidosScreen` | requests |
| [ ] | `S7-0121` | S7 · Detalhe do pedido #0121 (PENDENTE) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `S7-0087` | S7 · Detalhe do pedido #0087 (DEVOLVIDO) | `AppRoute.DetalhePedido` | `features/requests/RequestScreens.kt` · `DetalhePedidoScreen` | requests |
| [ ] | `P1t` | P1 · Perfil (Técnico DTI) | `AppRoute.Perfil (separador)` | `features/profile/PerfilScreen.kt` · `PerfilScreen` | profile |
| [ ] | `X1t` | X1 · Lembretes (F4) — Técnico DTI | `AppRoute.Lembretes` | `features/reminders/LembretesScreen.kt` · `LembretesScreen` | reminders |

## Perfil: Funcionalidades avançadas


### Roteamento de retransmissão: solicitante › Ajudador › DTI ou solicitante

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `R0` | R0 · Painel do Ajudador (novo) | `AppRoute.PainelAjudador` | `features/help_routing/PainelAjudadorScreen.kt` · `PainelAjudadorScreen` | help_routing |
| [ ] | `R1` | R1 · Pedir ajuda #0123 (avançada) | `AppRoute.PedirAjuda` | `features/help_routing/HelpScreens.kt` · `PedirAjudaScreen` | help_routing |
| [ ] | `R2` | R2 · Ajuda recebida (Ajudador) | `AppRoute.AjudaRecebida` | `features/help_routing/HelpScreens.kt` · `AjudaRecebidaScreen` | help_routing |
| [ ] | `R3` | R3 · Entrega em nome (DTI) | `AppRoute.EntregaEmNome(DTI)` | `features/help_routing/HelpScreens.kt` · `EntregaEmNomeScreen` | help_routing |
| [ ] | `R4` | R4 · Ajuda concluída (DTI) | `AppRoute.AjudaConcluida(DTI)` | `features/help_routing/HelpScreens.kt` · `AjudaConcluidaScreen` | help_routing |
| [ ] | `R3s` | R3 · Entrega em nome (solicitante) | `AppRoute.EntregaEmNome(SOLICITANTE)` | `features/help_routing/HelpScreens.kt` · `EntregaEmNomeScreen` | help_routing |
| [ ] | `R4s` | R4 · Ajuda concluída (solicitante) | `AppRoute.AjudaConcluida(SOLICITANTE)` | `features/help_routing/HelpScreens.kt` · `AjudaConcluidaScreen` | help_routing |

## Perfil: Variantes de dados


### Pedido #0119 • entrega ATRASADA

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S8-0119` | S8 · Devolver #0119 | `AppRoute.Devolver` | `features/returns/ReturnScreens.kt` · `DevolverScreen` | return |
| [ ] | `S11-0119` | S11 · Devolução registada #0119 | `AppRoute.DevolucaoRegistada` | `features/returns/ReturnScreens.kt` · `DevolucaoRegistadaScreen` | return |
| [ ] | `S9-0119` | S9 · Repassar #0119 (F5) | `AppRoute.Repassar` | `features/transfer/TransferScreens.kt` · `RepassarScreen` | transfer |
| [ ] | `S12-0119` | S12 · Wi-Fi Direct (offline) #0119 | `AppRoute.WifiDirect` | `features/transfer/TransferScreens.kt` · `WifiDirectScreen` | transfer |
| [ ] | `S10off-0119` | S10 · Código de repasse offline #0119 | `AppRoute.CodigoRepasse(OFFLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S10on-0119` | S10 · Código de repasse online #0119 | `AppRoute.CodigoRepasse(ONLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S13-0119` | S13 · Repasse concluído #0119 | `AppRoute.RepasseConcluido` | `features/transfer/TransferScreens.kt` · `RepasseConcluidoScreen` | transfer |
| [ ] | `R1-0119` | R1 · Pedir ajuda #0119 (avançada) | `AppRoute.PedirAjuda` | `features/help_routing/HelpScreens.kt` · `PedirAjudaScreen` | help_routing |

### Pedido #0121 • técnico em nome próprio

| ✓ | Código | Tela | Rota | Ficheiro Kotlin · Composable | Módulo |
|---|---|---|---|---|---|
| [ ] | `S8-0121` | S8 · Devolver #0121 | `AppRoute.Devolver` | `features/returns/ReturnScreens.kt` · `DevolverScreen` | return |
| [ ] | `S11-0121` | S11 · Devolução registada #0121 | `AppRoute.DevolucaoRegistada` | `features/returns/ReturnScreens.kt` · `DevolucaoRegistadaScreen` | return |
| [ ] | `S9-0121` | S9 · Repassar #0121 (F5) | `AppRoute.Repassar` | `features/transfer/TransferScreens.kt` · `RepassarScreen` | transfer |
| [ ] | `S12-0121` | S12 · Wi-Fi Direct (offline) #0121 | `AppRoute.WifiDirect` | `features/transfer/TransferScreens.kt` · `WifiDirectScreen` | transfer |
| [ ] | `S10off-0121` | S10 · Código de repasse offline #0121 | `AppRoute.CodigoRepasse(OFFLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S10on-0121` | S10 · Código de repasse online #0121 | `AppRoute.CodigoRepasse(ONLINE)` | `features/transfer/TransferScreens.kt` · `CodigoRepasseScreen` | transfer |
| [ ] | `S13-0121` | S13 · Repasse concluído #0121 | `AppRoute.RepasseConcluido` | `features/transfer/TransferScreens.kt` · `RepasseConcluidoScreen` | transfer |
| [ ] | `R1-0121` | R1 · Pedir ajuda #0121 (avançada) | `AppRoute.PedirAjuda` | `features/help_routing/HelpScreens.kt` · `PedirAjudaScreen` | help_routing |
