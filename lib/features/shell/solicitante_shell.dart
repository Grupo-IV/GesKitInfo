import 'package:flutter/material.dart';
import '../../core/routing/app_routes.dart';
import '../../core/routing/route_args.dart';
import '../../core/widgets/gk_bottom_nav.dart';
import '../common/placeholder_screen.dart';
import '../home/presentation/screens/inicio_solicitante_screen.dart';
import '../profile/presentation/screens/perfil_screen.dart';
import '../requests/presentation/screens/meus_pedidos_screen.dart';
import 'gk_shell.dart';

/// Shell do perfil Solicitante: Início · Pedidos · [FAB leitura] · Alertas · Perfil.
class SolicitanteShell extends StatelessWidget {
  const SolicitanteShell({super.key});

  @override
  Widget build(BuildContext context) {
    return GkShell(
      centerIcon: Icons.qr_code_scanner_rounded,
      centerTooltip: 'Ler código do pedido',
      onCenterTap: () => Navigator.of(context).pushNamed(
        AppRoutes.scan,
        arguments: const ScanArgs(mode: ScanMode.levantar),
      ),
      items: const [
        GkNavItem(icon: Icons.home_rounded, label: 'Início'),
        GkNavItem(icon: Icons.receipt_long_outlined, label: 'Pedidos'),
        GkNavItem(icon: Icons.notifications_none_rounded, label: 'Alertas'),
        GkNavItem(icon: Icons.person_outline_rounded, label: 'Perfil'),
      ],
      pages: const [
        InicioSolicitanteScreen(),
        MeusPedidosScreen(inShell: true),
        PlaceholderScreen(title: 'Alertas', inShell: true, showBack: false),
        PerfilScreen(inShell: true),
      ],
    );
  }
}
