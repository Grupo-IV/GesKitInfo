import 'package:flutter/material.dart';
import 'app.dart';
import 'core/di/register_mocks.dart';
import 'state/app_state.dart';

/// Ponto de entrada. Configura a injecção de dependências com as
/// implementações **simuladas** (Etapa 2) e arranca a aplicação.
void main() {
  WidgetsFlutterBinding.ensureInitialized();
  final state = AppState();
  registerMocks(state);
  runApp(GesKitInfoApp(state: state));
}
