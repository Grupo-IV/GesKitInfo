import 'package:flutter/material.dart';
import 'app_colors.dart';

/// Famílias e estilos tipográficos do GesKitInfo.
///
/// - **Plus Jakarta Sans** — títulos e rótulos fortes.
/// - **Inter** — corpo de texto.
/// - **JetBrains Mono** — códigos (EQ-xxxx / #0123).
abstract final class AppType {
  static const String display = 'Plus Jakarta Sans';
  static const String body = 'Inter';
  static const String mono = 'JetBrains Mono';

  // Títulos (Plus Jakarta Sans)
  static const TextStyle h1 = TextStyle(
    fontFamily: display,
    fontSize: 20,
    height: 26 / 20,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.2,
    color: AppColors.ink,
  );
  static const TextStyle h2 = TextStyle(
    fontFamily: display,
    fontSize: 18,
    height: 24 / 18,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.2,
    color: AppColors.ink,
  );
  static const TextStyle sectionTitle = TextStyle(
    fontFamily: display,
    fontSize: 15,
    height: 20 / 15,
    fontWeight: FontWeight.w700,
    color: AppColors.ink,
  );
  static const TextStyle label = TextStyle(
    fontFamily: display,
    fontSize: 13,
    height: 18 / 13,
    fontWeight: FontWeight.w700,
    color: AppColors.ink,
  );
  static const TextStyle button = TextStyle(
    fontFamily: display,
    fontSize: 14,
    height: 20 / 14,
    fontWeight: FontWeight.w700,
  );

  // Corpo (Inter)
  static const TextStyle body14 = TextStyle(
    fontFamily: body,
    fontSize: 14,
    height: 20 / 14,
    fontWeight: FontWeight.w400,
    color: AppColors.ink,
  );
  static const TextStyle body13 = TextStyle(
    fontFamily: body,
    fontSize: 13,
    height: 18 / 13,
    fontWeight: FontWeight.w400,
    color: AppColors.ink,
  );
  static const TextStyle caption = TextStyle(
    fontFamily: body,
    fontSize: 12,
    height: 17 / 12,
    fontWeight: FontWeight.w400,
    color: AppColors.inkMuted,
  );
  static const TextStyle captionStrong = TextStyle(
    fontFamily: body,
    fontSize: 12,
    height: 17 / 12,
    fontWeight: FontWeight.w600,
    color: AppColors.ink,
  );

  // Códigos (JetBrains Mono)
  static const TextStyle code = TextStyle(
    fontFamily: mono,
    fontSize: 14,
    fontWeight: FontWeight.w500,
    color: AppColors.ink,
    letterSpacing: 0.5,
  );
  static const TextStyle codeLarge = TextStyle(
    fontFamily: mono,
    fontSize: 28,
    fontWeight: FontWeight.w700,
    color: AppColors.ink,
    letterSpacing: 2,
  );
}
