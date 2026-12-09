import 'package:flutter/widgets.dart';

/// Raios de canto padrão, extraídos do protótipo.
abstract final class AppRadius {
  static const double chip = 9999; // pill
  static const double field = 16; // campos de formulário
  static const double card = 20; // cartões
  static const double sheet = 24; // conteúdo branco sobre o header
  static const double sheetLarge = 28; // variante maior do sheet

  static const BorderRadius cardR = BorderRadius.all(Radius.circular(card));
  static const BorderRadius fieldR = BorderRadius.all(Radius.circular(field));
  static const BorderRadius sheetTop = BorderRadius.only(
    topLeft: Radius.circular(sheet),
    topRight: Radius.circular(sheet),
  );
}
