import 'package:flutter/material.dart';

/// Paleta do GesKitInfo, extraída do protótipo (confirmada nos `code.html`).
///
/// Nenhuma tela deve usar cores "mágicas": todas vêm daqui ou do [ThemeData].
abstract final class AppColors {
  // Roxo da marca
  static const Color primary = Color(0xFF4524BD); // headers, botões, FAB
  static const Color primaryDark = Color(0xFF241459); // banners escuros
  static const Color primarySoft = Color(0xFFF1EDFF); // fundos de ícones, chips suaves

  // Acento lima — CTA secundário
  static const Color accent = Color(0xFFE5F245);

  // Texto
  static const Color ink = Color(0xFF17132B);
  static const Color inkMuted = Color(0xFF5A5670);

  // Superfícies
  static const Color surface = Color(0xFFFFFFFF);
  static const Color surfaceAlt = Color(0xFFF6F5FA); // cartões
  static const Color border = Color(0xFFEAE7F5);
  static const Color borderStrong = Color(0xFFD5D0E6);

  // Estados
  static const Color success = Color(0xFF15803D);
  static const Color successSoft = Color(0xFFDCFCE7);
  static const Color danger = Color(0xFFBA1A1A);
  static const Color dangerSoft = Color(0xFFFFDAD6);
  static const Color warning = Color(0xFFB45309);
  static const Color warningSoft = Color(0xFFFEF3C7);

  // Logo "Ciclo"
  static const Color logoBg = Color(0xFF232329);
  static const Color logoArrow = Color(0xFFF59E0B);

  // Branco com opacidade (botões sobre o header roxo)
  static const Color onPrimarySoft = Color(0x26FFFFFF); // ~15%
}
