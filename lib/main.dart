import 'package:flutter/material.dart';
import 'app.dart';

/// Ponto de entrada. A injecção de dependências (repositórios e serviços
/// simulados) é configurada aqui à medida que as camadas forem adicionadas.
void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const GesKitInfoApp());
}
