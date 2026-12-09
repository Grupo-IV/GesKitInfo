/// Nomes de rota do GesKitInfo (constantes, sem go_router).
///
/// A navegação usa [Navigator] + `onGenerateRoute` (ver `app_router.dart`) com
/// argumentos tipados (ver `route_args.dart`).
abstract final class AppRoutes {
  // Acesso (F1, F2)
  static const login = '/login'; // Main · A1
  static const registo = '/registo'; // A2
  static const google = '/google'; // A3

  // Shells por perfil
  static const solicitanteShell = '/solicitante';
  static const tecnicoShell = '/tecnico';

  // Início (tabs dos shells, também acessíveis por rota)
  static const inicioSolicitante = '/inicio'; // S1
  static const inicioTecnico = '/inicio-tecnico'; // T1

  // Leitura de código (C1a/C1a-rep/C1b/C1c) — ScanScreen parametrizada
  static const scan = '/scan';

  // Levantamento do solicitante (F3)
  static const confirmarLevantamento = '/levantamento/confirmar'; // S2
  static const detalheEquipamento = '/equipamento/detalhe'; // S3 / S3c / S3t
  static const relatarProblema = '/equipamento/problema'; // S4 / S4t
  static const levantamentoConcluido = '/levantamento/concluido'; // S5

  // Técnico: compor e registar pedido (F3)
  static const comporPedido = '/tecnico/compor'; // T2 / T2b
  static const pedidoRegistado = '/tecnico/registado'; // T3
  static const comprovativo = '/tecnico/comprovativo'; // T4 / T4m

  // Recepção
  static const conferirDevolucao = '/recepcao/conferir'; // T5
  static const recepcaoConcluida = '/recepcao/concluida'; // T6

  // Pedidos, detalhe e devolução (F6, F7)
  static const meusPedidos = '/pedidos'; // S6 / S6t
  static const detalhePedido = '/pedidos/detalhe'; // S7
  static const devolver = '/devolver'; // S8
  static const devolucaoRegistada = '/devolucao/registada'; // S11

  // Repasse (F5)
  static const repassar = '/repassar'; // S9
  static const wifiDirect = '/repasse/wifi-direct'; // S12
  static const codigoRepasse = '/repasse/codigo'; // S10off / S10on
  static const repasseConcluido = '/repasse/concluido'; // S13
  static const confirmarRepasse = '/repasse/confirmar'; // S2r
  static const repasseRecebido = '/repasse/recebido'; // S5r

  // Locais (F8)
  static const locais = '/locais'; // L1
  static const detalheLocal = '/locais/detalhe'; // L2
  static const registarLocal = '/locais/registar'; // L3

  // Lembretes (F4) e erros
  static const lembretes = '/lembretes'; // X1 / X1t
  static const erros = '/erros'; // X3

  // Perfil
  static const perfil = '/perfil'; // P1 / P1t

  // Ajuda / roteamento de retransmissão (avançada)
  static const pedirAjuda = '/ajuda/pedir'; // R1
  static const ajudaRecebida = '/ajuda/recebida'; // R2
  static const entregaEmNome = '/ajuda/entrega'; // R3 / R3s
  static const ajudaConcluida = '/ajuda/concluida'; // R4 / R4s
}
