import 'package:flutter/material.dart';
import 'core/routing/app_router.dart';
import 'core/routing/app_routes.dart';
import 'core/theme/app_theme.dart';
import 'state/app_scope.dart';
import 'state/app_state.dart';

/// Raiz da aplicação: [MaterialApp] com tema, `onGenerateRoute` e [AppScope].
class GesKitInfoApp extends StatefulWidget {
  const GesKitInfoApp({super.key, this.state});

  /// Estado global (injectado em `main`). Se omisso, cria um próprio (testes).
  final AppState? state;

  @override
  State<GesKitInfoApp> createState() => _GesKitInfoAppState();
}

class _GesKitInfoAppState extends State<GesKitInfoApp> {
  late final AppState _state = widget.state ?? AppState();

  @override
  void dispose() {
    if (widget.state == null) _state.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AppScope(
      state: _state,
      child: MaterialApp(
        title: 'GesKitInfo',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light(),
        initialRoute: AppRoutes.login,
        onGenerateRoute: AppRouter.onGenerateRoute,
      ),
    );
  }
}
