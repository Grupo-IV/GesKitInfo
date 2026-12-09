import 'package:flutter/material.dart';
import '../../features/common/placeholder_screen.dart';
import '../../features/shell/solicitante_shell.dart';
import '../../features/shell/tecnico_shell.dart';
import 'app_routes.dart';

/// Gerador central de rotas (`onGenerateRoute`).
///
/// À medida que cada funcionalidade é implementada, a sua tela real substitui o
/// [PlaceholderScreen] no `switch` abaixo.
class AppRouter {
  static Route<dynamic> onGenerateRoute(RouteSettings settings) {
    final name = settings.name;

    Widget page;
    switch (name) {
      case AppRoutes.solicitanteShell:
        page = const SolicitanteShell();
      case AppRoutes.tecnicoShell:
        page = const TecnicoShell();
      case AppRoutes.login:
        page = const PlaceholderScreen(title: 'Entrar', subtitle: 'GesKitInfo (F2)', showBack: false);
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
