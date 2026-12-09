import 'package:flutter/material.dart';
import 'core/routing/app_router.dart';
import 'core/routing/app_routes.dart';
import 'core/theme/app_theme.dart';
import 'state/app_scope.dart';
import 'state/app_state.dart';

/// Raiz da aplicação: [MaterialApp] com tema, `onGenerateRoute` e [AppScope].
class GesKitInfoApp extends StatefulWidget {
  const GesKitInfoApp({super.key});

  @override
  State<GesKitInfoApp> createState() => _GesKitInfoAppState();
}

class _GesKitInfoAppState extends State<GesKitInfoApp> {
  final AppState _state = AppState();

  @override
  void dispose() {
    _state.dispose();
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
