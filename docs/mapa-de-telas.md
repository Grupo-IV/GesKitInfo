# Mapa de Telas — GesKitInfo (Etapa 2)

Checklist tela → rota Flutter → ficheiro Dart → módulo → perfil. Marca `[x]` quando a tela estiver implementada e comparada com o `screen.png`.

As **variantes** (ex.: `S7-0119`) não são telas novas: são a mesma tela alimentada por dados diferentes (id passado como argumento de rota).

Total de entradas no `GK_MAP`: **83**.


## Perfil: Solicitante


### Acesso e comum (F1, F2, F4)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `Main` | A1 · Login (F2) | `/login` | `lib/features/auth/presentation/screens/login_screen.dart` | auth |
| [ ] | `A2` | A2 · Registo (F1) | `/registo` | `lib/features/auth/presentation/screens/registo_screen.dart` | auth |
| [ ] | `A3` | A3 · Google Credential Manager | `/google` | `lib/features/auth/presentation/screens/google_credential_screen.dart` | auth |
| [ ] | `P1` | P1 · Perfil (Solicitante) | `/perfil` | `lib/features/profile/presentation/screens/perfil_screen.dart` | profile |
| [ ] | `X1` | X1 · Lembretes (F4) — Solicitante | `/lembretes` | `lib/features/reminders/presentation/screens/lembretes_screen.dart` | reminders |
| [ ] | `X3` | X3 · Erros globais | `/erros` | `lib/features/errors/presentation/screens/erros_screen.dart` | errors |

### Levantamento de equipamento (F3)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S1` | S1 · Início solicitante | `/inicio` | `lib/features/home/presentation/screens/inicio_solicitante_screen.dart` | home |
| [ ] | `C1a` | C1a · Ler código (Levantar) | `/scan/levantar` | `lib/features/scan/presentation/screens/scan_screen.dart` | scan |
| [ ] | `S2` | S2 · Confirmar levantamento | `/levantamento/confirmar` | `lib/features/pickup/presentation/screens/confirmar_levantamento_screen.dart` | pickup |
| [ ] | `S3-0412` | S3 · Detalhe EQ-0412 | `/equipamento/detalhe` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | pickup |
| [ ] | `S4-0412` | S4 · Relatar problema EQ-0412 | `/equipamento/problema` | `lib/features/pickup/presentation/screens/relatar_problema_screen.dart` | pickup |
| [ ] | `S3-0188` | S3 · Detalhe EQ-0188 | `/equipamento/detalhe` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | pickup |
| [ ] | `S4-0188` | S4 · Relatar problema EQ-0188 | `/equipamento/problema` | `lib/features/pickup/presentation/screens/relatar_problema_screen.dart` | pickup |
| [ ] | `S5` | S5 · Levantamento concluído | `/levantamento/concluido` | `lib/features/pickup/presentation/screens/levantamento_concluido_screen.dart` | pickup |

### Pedidos, detalhe e devolução (F6, F7)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S6` | S6 · Meus pedidos (F6) — Solicitante | `/pedidos` | `lib/features/requests/presentation/screens/meus_pedidos_screen.dart` | requests |
| [ ] | `S7` | S7 · Detalhe do pedido #0123 (PENDENTE) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `S8` | S8 · Devolver #0123 | `/devolver` | `lib/features/return/presentation/screens/devolver_screen.dart` | return |
| [ ] | `S11` | S11 · Devolução registada #0123 | `/devolucao/registada` | `lib/features/return/presentation/screens/devolucao_registada_screen.dart` | return |
| [ ] | `S7-0119` | S7 · Detalhe do pedido #0119 (PENDENTE) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `S7-0112` | S7 · Detalhe do pedido #0112 (REPASSADO) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `S7-0104` | S7 · Detalhe do pedido #0104 (DEVOLVIDO) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `S7-0098` | S7 · Detalhe do pedido #0098 (ARQUIVADO) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |

### Repasse de pedido (F5)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S9` | S9 · Repassar #0123 (F5) | `/repassar` | `lib/features/transfer/presentation/screens/repassar_screen.dart` | transfer |
| [ ] | `S12` | S12 · Wi-Fi Direct (offline) #0123 | `/repasse/wifi-direct` | `lib/features/transfer/presentation/screens/wifi_direct_screen.dart` | transfer |
| [ ] | `S10off` | S10 · Código de repasse offline #0123 | `/repasse/codigo-offline` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S10on` | S10 · Código de repasse online #0123 | `/repasse/codigo-online` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S13` | S13 · Repasse concluído #0123 | `/repasse/concluido` | `lib/features/transfer/presentation/screens/repasse_concluido_screen.dart` | transfer |
| [ ] | `C1a-rep` | C1a · Ler código (Repasse) | `/scan/repasse` | `lib/features/scan/presentation/screens/scan_screen.dart` | scan |
| [ ] | `S2r` | S2 · Confirmar repasse (destinatário) | `/repasse/confirmar-destinatario` | `lib/features/transfer/presentation/screens/confirmar_repasse_screen.dart` | transfer |
| [ ] | `S5r` | S5r · Repasse recebido (destinatário) | `/repasse/recebido` | `lib/features/transfer/presentation/screens/repasse_recebido_screen.dart` | transfer |

## Perfil: Técnico DTI


### Registo de pedido (F3)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `T1` | T1 · Início técnico DTI | `/inicio-tecnico` | `lib/features/home/presentation/screens/inicio_tecnico_screen.dart` | home |
| [ ] | `T2` | T2 · Compor pedido (F3) | `/tecnico/compor` | `lib/features/technician_order/presentation/screens/compor_pedido_screen.dart` | technician_order |
| [ ] | `C1c` | C1c · Ler equipamento | `/scan/equipamento` | `lib/features/scan/presentation/screens/scan_screen.dart` | scan |
| [ ] | `T2b` | T2 · Compor pedido (F3) — após leitura | `/tecnico/compor` | `lib/features/technician_order/presentation/screens/compor_pedido_screen.dart` | technician_order |
| [ ] | `S3c-0412` | S3 · Detalhe EQ-0412 (consulta) | `/equipamento/consulta` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | technician_order |
| [ ] | `S3c-0188` | S3 · Detalhe EQ-0188 (consulta) | `/equipamento/consulta` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | technician_order |
| [ ] | `S3c-0350` | S3 · Detalhe EQ-0350 (consulta) | `/equipamento/consulta` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | technician_order |
| [ ] | `T3` | T3 · Pedido registado (QR) | `/tecnico/registado` | `lib/features/technician_order/presentation/screens/pedido_registado_screen.dart` | technician_order |
| [ ] | `T4` | T4 · Comprovativo | `/tecnico/comprovativo` | `lib/features/technician_order/presentation/screens/comprovativo_screen.dart` | technician_order |
| [ ] | `T4m` | T4 · Comprovativo (em nome próprio) | `/tecnico/comprovativo-proprio` | `lib/features/technician_order/presentation/screens/comprovativo_screen.dart` | technician_order |

### Recepção de devolução

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `C1b` | C1b · Receber equipamento | `/scan/receber` | `lib/features/scan/presentation/screens/scan_screen.dart` | scan |
| [ ] | `T5` | T5 · Conferir devolução #0123 (NORMAL) | `/recepcao/conferir` | `lib/features/reception/presentation/screens/conferir_devolucao_screen.dart` | reception |
| [ ] | `S3t-0412` | S3 · Detalhe EQ-0412 | `/equipamento/detalhe-tecnico` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | reception |
| [ ] | `S4t-0412` | S4 · Relatar problema EQ-0412 | `/equipamento/problema-tecnico` | `lib/features/pickup/presentation/screens/relatar_problema_screen.dart` | reception |
| [ ] | `S3t-0188` | S3 · Detalhe EQ-0188 | `/equipamento/detalhe-tecnico` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | reception |
| [ ] | `S4t-0188` | S4 · Relatar problema EQ-0188 | `/equipamento/problema-tecnico` | `lib/features/pickup/presentation/screens/relatar_problema_screen.dart` | reception |
| [ ] | `T6` | T6 · Recepção concluída #0123 | `/recepcao/concluida` | `lib/features/reception/presentation/screens/recepcao_concluida_screen.dart` | reception |
| [ ] | `T5-0119` | T5 · Conferir devolução #0119 (ATRASADA) | `/recepcao/conferir` | `lib/features/reception/presentation/screens/conferir_devolucao_screen.dart` | reception |
| [ ] | `S3t-0301` | S3 · Detalhe EQ-0301 | `/equipamento/detalhe-tecnico` | `lib/features/pickup/presentation/screens/detalhe_equipamento_screen.dart` | reception |
| [ ] | `S4t-0301` | S4 · Relatar problema EQ-0301 | `/equipamento/problema-tecnico` | `lib/features/pickup/presentation/screens/relatar_problema_screen.dart` | reception |
| [ ] | `T6-0119` | T6 · Recepção concluída #0119 | `/recepcao/concluida` | `lib/features/reception/presentation/screens/recepcao_concluida_screen.dart` | reception |

### Locais (F8)

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `L1` | L1 · Lista de locais (F8) | `/locais` | `lib/features/locations/presentation/screens/lista_locais_screen.dart` | locations |
| [ ] | `L2-dti` | L2 · Detalhe de local — DTI Central • Bloco A | `/locais/detalhe` | `lib/features/locations/presentation/screens/detalhe_local_screen.dart` | locations |
| [ ] | `L2-sala` | L2 · Detalhe de local — Sala dos Professores | `/locais/detalhe` | `lib/features/locations/presentation/screens/detalhe_local_screen.dart` | locations |
| [ ] | `L2-est` | L2 · Detalhe de local — Estacionamento Professores e Convidados | `/locais/detalhe` | `lib/features/locations/presentation/screens/detalhe_local_screen.dart` | locations |
| [ ] | `L3` | L3 · Registar local (F8) | `/locais/registar` | `lib/features/locations/presentation/screens/registar_local_screen.dart` | locations |

### Pedidos próprios e perfil do técnico

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S6t` | S6 · Meus pedidos (F6) — Técnico DTI | `/pedidos-tecnico` | `lib/features/requests/presentation/screens/meus_pedidos_screen.dart` | requests |
| [ ] | `S7-0121` | S7 · Detalhe do pedido #0121 (PENDENTE) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `S7-0087` | S7 · Detalhe do pedido #0087 (DEVOLVIDO) | `/pedidos/detalhe` | `lib/features/requests/presentation/screens/detalhe_pedido_screen.dart` | requests |
| [ ] | `P1t` | P1 · Perfil (Técnico DTI) | `/perfil-tecnico` | `lib/features/profile/presentation/screens/perfil_tecnico_screen.dart` | profile |
| [ ] | `X1t` | X1 · Lembretes (F4) — Técnico DTI | `/lembretes-tecnico` | `lib/features/reminders/presentation/screens/lembretes_tecnico_screen.dart` | reminders |

## Perfil: Funcionalidades avançadas


### Roteamento de retransmissão: solicitante › Ajudador › DTI ou solicitante

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `R1` | R1 · Pedir ajuda #0123 (avançada) | `/ajuda/pedir` | `lib/features/help_routing/presentation/screens/pedir_ajuda_screen.dart` | help_routing |
| [ ] | `R2` | R2 · Ajuda recebida (Ajudador) | `/ajuda/recebida` | `lib/features/help_routing/presentation/screens/ajuda_recebida_screen.dart` | help_routing |
| [ ] | `R3` | R3 · Entrega em nome (DTI) | `/ajuda/entrega-dti` | `lib/features/help_routing/presentation/screens/entrega_em_nome_screen.dart` | help_routing |
| [ ] | `R4` | R4 · Ajuda concluída (DTI) | `/ajuda/concluida-dti` | `lib/features/help_routing/presentation/screens/ajuda_concluida_screen.dart` | help_routing |
| [ ] | `R3s` | R3 · Entrega em nome (solicitante) | `/ajuda/entrega-solicitante` | `lib/features/help_routing/presentation/screens/entrega_em_nome_screen.dart` | help_routing |
| [ ] | `R4s` | R4 · Ajuda concluída (solicitante) | `/ajuda/concluida-solicitante` | `lib/features/help_routing/presentation/screens/ajuda_concluida_screen.dart` | help_routing |

## Perfil: Variantes de dados


### Pedido #0119 • entrega ATRASADA

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S8-0119` | S8 · Devolver #0119 | `/devolver` | `lib/features/return/presentation/screens/devolver_screen.dart` | return |
| [ ] | `S11-0119` | S11 · Devolução registada #0119 | `/devolucao/registada` | `lib/features/return/presentation/screens/devolucao_registada_screen.dart` | return |
| [ ] | `S9-0119` | S9 · Repassar #0119 (F5) | `/repassar` | `lib/features/transfer/presentation/screens/repassar_screen.dart` | transfer |
| [ ] | `S12-0119` | S12 · Wi-Fi Direct (offline) #0119 | `/repasse/wifi-direct` | `lib/features/transfer/presentation/screens/wifi_direct_screen.dart` | transfer |
| [ ] | `S10off-0119` | S10 · Código de repasse offline #0119 | `/repasse/codigo-offline` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S10on-0119` | S10 · Código de repasse online #0119 | `/repasse/codigo-online` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S13-0119` | S13 · Repasse concluído #0119 | `/repasse/concluido` | `lib/features/transfer/presentation/screens/repasse_concluido_screen.dart` | transfer |
| [ ] | `R1-0119` | R1 · Pedir ajuda #0119 (avançada) | `/ajuda/pedir` | `lib/features/help_routing/presentation/screens/pedir_ajuda_screen.dart` | help_routing |

### Pedido #0121 • técnico em nome próprio

| ✓ | Código | Tela | Rota | Ficheiro Dart | Módulo |
|---|---|---|---|---|---|
| [ ] | `S8-0121` | S8 · Devolver #0121 | `/devolver` | `lib/features/return/presentation/screens/devolver_screen.dart` | return |
| [ ] | `S11-0121` | S11 · Devolução registada #0121 | `/devolucao/registada` | `lib/features/return/presentation/screens/devolucao_registada_screen.dart` | return |
| [ ] | `S9-0121` | S9 · Repassar #0121 (F5) | `/repassar` | `lib/features/transfer/presentation/screens/repassar_screen.dart` | transfer |
| [ ] | `S12-0121` | S12 · Wi-Fi Direct (offline) #0121 | `/repasse/wifi-direct` | `lib/features/transfer/presentation/screens/wifi_direct_screen.dart` | transfer |
| [ ] | `S10off-0121` | S10 · Código de repasse offline #0121 | `/repasse/codigo-offline` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S10on-0121` | S10 · Código de repasse online #0121 | `/repasse/codigo-online` | `lib/features/transfer/presentation/screens/codigo_repasse_screen.dart` | transfer |
| [ ] | `S13-0121` | S13 · Repasse concluído #0121 | `/repasse/concluido` | `lib/features/transfer/presentation/screens/repasse_concluido_screen.dart` | transfer |
| [ ] | `R1-0121` | R1 · Pedir ajuda #0121 (avançada) | `/ajuda/pedir` | `lib/features/help_routing/presentation/screens/pedir_ajuda_screen.dart` | help_routing |
