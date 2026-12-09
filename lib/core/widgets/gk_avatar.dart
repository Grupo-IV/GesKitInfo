import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Avatar circular com iniciais (ex.: "AR" para Ana Ramos).
class GkAvatar extends StatelessWidget {
  const GkAvatar({
    super.key,
    required this.initials,
    this.size = 40,
    this.background,
    this.foreground,
  });

  final String initials;
  final double size;
  final Color? background;
  final Color? foreground;

  /// Deriva iniciais de um nome completo ("Ana Ramos" → "AR").
  factory GkAvatar.fromName(String name, {double size = 40, Color? background, Color? foreground}) {
    final parts = name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
    final ini = parts.isEmpty
        ? '?'
        : parts.length == 1
            ? parts.first.substring(0, 1).toUpperCase()
            : (parts.first.substring(0, 1) + parts.last.substring(0, 1)).toUpperCase();
    return GkAvatar(initials: ini, size: size, background: background, foreground: foreground);
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      alignment: Alignment.center,
      decoration: BoxDecoration(
        color: background ?? AppColors.primarySoft,
        shape: BoxShape.circle,
      ),
      child: Text(
        initials,
        style: AppType.label.copyWith(
          color: foreground ?? AppColors.primary,
          fontSize: size * 0.35,
        ),
      ),
    );
  }
}
