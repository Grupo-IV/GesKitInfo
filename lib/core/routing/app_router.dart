import 'package:flutter/material.dart';
import '../../features/auth/presentation/screens/google_credential_screen.dart';
import '../../features/auth/presentation/screens/login_screen.dart';
import '../../features/auth/presentation/screens/registo_screen.dart';
import '../../features/common/placeholder_screen.dart';
import '../../features/errors/presentation/screens/erros_screen.dart';
import '../../features/reminders/presentation/screens/lembretes_screen.dart';
import '../../features/home/presentation/screens/inicio_solicitante_screen.dart';
import '../../features/home/presentation/screens/inicio_tecnico_screen.dart';
import '../../features/technician_order/presentation/screens/comprovativo_screen.dart';
import '../../features/technician_order/presentation/screens/compor_pedido_screen.dart';
import '../../features/technician_order/presentation/screens/pedido_registado_screen.dart';
import '../../features/pickup/presentation/screens/confirmar_levantamento_screen.dart';
import '../../features/pickup/presentation/screens/detalhe_equipamento_screen.dart';
import '../../features/pickup/presentation/screens/levantamento_concluido_screen.dart';
import '../../features/pickup/presentation/screens/relatar_problema_screen.dart';
import '../../features/locations/presentation/screens/detalhe_local_screen.dart';
import '../../features/locations/presentation/screens/lista_locais_screen.dart';
import '../../features/locations/presentation/screens/registar_local_screen.dart';
import '../../features/profile/presentation/screens/perfil_screen.dart';
import '../../features/reception/presentation/screens/conferir_devolucao_screen.dart';
import '../../features/reception/presentation/screens/recepcao_concluida_screen.dart';
import '../../features/requests/presentation/screens/detalhe_pedido_screen.dart';
import '../../features/requests/presentation/screens/meus_pedidos_screen.dart';
import '../../features/return/presentation/screens/devolucao_registada_screen.dart';
import '../../features/return/presentation/screens/devolver_screen.dart';
import '../../features/help_routing/presentation/screens/ajuda_concluida_screen.dart';
import '../../features/help_routing/presentation/screens/ajuda_recebida_screen.dart';
import '../../features/help_routing/presentation/screens/entrega_em_nome_screen.dart';
import '../../features/help_routing/presentation/screens/pedir_ajuda_screen.dart';
import '../../features/scan/presentation/screens/scan_screen.dart';
import '../../features/transfer/presentation/screens/codigo_repasse_screen.dart';
import '../../features/transfer/presentation/screens/confirmar_repasse_screen.dart';
import '../../features/transfer/presentation/screens/repassar_screen.dart';
import '../../features/transfer/presentation/screens/repasse_concluido_screen.dart';
import '../../features/transfer/presentation/screens/repasse_recebido_screen.dart';
import '../../features/transfer/presentation/screens/wifi_direct_screen.dart';
import '../../features/shell/solicitante_shell.dart';
import '../../features/shell/tecnico_shell.dart';
import 'app_routes.dart';
import 'route_args.dart';

/// Gerador central de rotas (`onGenerateRoute`).
///
/// À medida que cada funcionalidade é implementada, a sua tela real substitui o
/// [PlaceholderScreen] no `switch` abaixo.
class AppRouter {
  static Route<dynamic> onGenerateRoute(RouteSettings settings) {
    final name = settings.name;
    final args = settings.arguments;

    Widget page;
    switch (name) {
      case AppRoutes.solicitanteShell:
        page = const SolicitanteShell();
      case AppRoutes.tecnicoShell:
        page = const TecnicoShell();
      case AppRoutes.login:
        page = const LoginScreen();
      case AppRoutes.registo:
        page = const RegistoScreen();
      case AppRoutes.google:
        page = const GoogleCredentialScreen();
      case AppRoutes.perfil:
        page = const PerfilScreen();
      case AppRoutes.inicioSolicitante:
        page = const InicioSolicitanteScreen();
      case AppRoutes.inicioTecnico:
        page = const InicioTecnicoScreen();
      case AppRoutes.comporPedido:
        page = const ComporPedidoScreen();
      case AppRoutes.pedidoRegistado:
        page = PedidoRegistadoScreen(args: args as RequestArgs);
      case AppRoutes.comprovativo:
        page = ComprovativoScreen(args: args as ComprovativoArgs);
      case AppRoutes.conferirDevolucao:
        page = ConferirDevolucaoScreen(args: args as RequestArgs);
      case AppRoutes.recepcaoConcluida:
        page = RecepcaoConcluidaScreen(args: args as RequestArgs);
      case AppRoutes.meusPedidos:
        page = const MeusPedidosScreen();
      case AppRoutes.detalhePedido:
        page = DetalhePedidoScreen(args: args as RequestArgs);
      case AppRoutes.devolver:
        page = DevolverScreen(args: args as RequestArgs);
      case AppRoutes.devolucaoRegistada:
        page = DevolucaoRegistadaScreen(args: args as RequestArgs);
      case AppRoutes.scan:
        page = ScanScreen(args: args as ScanArgs);
      case AppRoutes.confirmarLevantamento:
        page = ConfirmarLevantamentoScreen(args: args as RequestArgs);
      case AppRoutes.detalheEquipamento:
        page = DetalheEquipamentoScreen(args: args as EquipmentArgs);
      case AppRoutes.relatarProblema:
        page = RelatarProblemaScreen(args: args as ProblemArgs);
      case AppRoutes.levantamentoConcluido:
        page = LevantamentoConcluidoScreen(args: args as RequestArgs);
      case AppRoutes.locais:
        page = const ListaLocaisScreen();
      case AppRoutes.detalheLocal:
        page = DetalheLocalScreen(args: args as LocationArgs);
      case AppRoutes.registarLocal:
        page = const RegistarLocalScreen();
      case AppRoutes.repassar:
        page = RepassarScreen(args: args as RequestArgs);
      case AppRoutes.wifiDirect:
        page = WifiDirectScreen(args: args as TransferArgs);
      case AppRoutes.codigoRepasse:
        page = CodigoRepasseScreen(args: args as TransferArgs);
      case AppRoutes.repasseConcluido:
        page = RepasseConcluidoScreen(args: args as RequestArgs);
      case AppRoutes.confirmarRepasse:
        page = ConfirmarRepasseScreen(args: args as RequestArgs);
      case AppRoutes.repasseRecebido:
        page = RepasseRecebidoScreen(args: args as RequestArgs);
      case AppRoutes.pedirAjuda:
        page = PedirAjudaScreen(args: args as RequestArgs);
      case AppRoutes.ajudaRecebida:
        page = AjudaRecebidaScreen(args: args as RequestArgs);
      case AppRoutes.entregaEmNome:
        page = EntregaEmNomeScreen(args: args as HelpDeliveryArgs);
      case AppRoutes.ajudaConcluida:
        page = AjudaConcluidaScreen(args: args as HelpDeliveryArgs);
      case AppRoutes.lembretes:
        page = const LembretesScreen();
      case AppRoutes.erros:
        page = const ErrosScreen();
      default:
        page = PlaceholderScreen(title: _titleFor(name));
    }

    return MaterialPageRoute<dynamic>(
      builder: (_) => page,
      settings: settings,
    );
  }

  static String _titleFor(String? route) {
    if (route == null) return 'GesKitInfo';
    return route.split('/').where((s) => s.isNotEmpty).join(' · ');
  }
}
