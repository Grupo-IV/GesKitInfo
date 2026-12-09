import 'package:flutter/material.dart';
import '../../core/routing/app_routes.dart';
import '../../core/widgets/gk_bottom_nav.dart';
import '../common/placeholder_screen.dart';
import '../home/presentation/screens/inicio_tecnico_screen.dart';
import '../locations/presentation/screens/lista_locais_screen.dart';
import '../profile/presentation/screens/perfil_screen.dart';
import 'gk_shell.dart';

/// Shell do perfil Técnico DTI: Início · Pedidos · [FAB novo pedido] · Locais · Perfil.
class TecnicoShell extends StatelessWidget {
  const TecnicoShell({super.key});

  @override
  Widget build(BuildContext context) {
    return GkShell(
      centerIcon: Icons.add_rounded,
      centerTooltip: 'Novo pedido',
      onCenterTap: () => Navigator.of(context).pushNamed(AppRoutes.comporPedido),
      items: const [
        GkNavItem(icon: Icons.home_rounded, label: 'Início'),
        GkNavItem(icon: Icons.receipt_long_outlined, label: 'Pedidos'),
        GkNavItem(icon: Icons.place_outlined, label: 'Locais'),
        GkNavItem(icon: Icons.person_outline_rounded, label: 'Perfil'),
      ],
      pages: const [
        InicioTecnicoScreen(),
        PlaceholderScreen(title: 'Meus pedidos', subtitle: 'Técnico DTI', inShell: true, showBack: false),
        ListaLocaisScreen(inShell: true),
        PerfilScreen(inShell: true),
      ],
    );
  }
}
