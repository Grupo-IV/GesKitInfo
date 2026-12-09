import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

enum GkButtonVariant {
  /// Roxo, texto branco.
  primary,

  /// Lima, texto escuro.
  accent,

  /// Superfície suave, texto escuro, borda.
  neutral,

  /// Só texto roxo.
  text,

  /// Só texto vermelho (acções destrutivas).
  danger,
}

/// Botão pill padrão (altura ~48, raio total).
class GkButton extends StatelessWidget {
  const GkButton({
    super.key,
    required this.label,
    this.onPressed,
    this.variant = GkButtonVariant.primary,
    this.icon,
    this.expand = true,
  });

  final String label;
  final VoidCallback? onPressed;
  final GkButtonVariant variant;
  final IconData? icon;
  final bool expand;

  @override
  Widget build(BuildContext context) {
    final (bg, fg, border) = switch (variant) {
      GkButtonVariant.primary => (AppColors.primary, Colors.white, null),
      GkButtonVariant.accent => (AppColors.accent, AppColors.ink, null),
      GkButtonVariant.neutral => (AppColors.surfaceAlt, AppColors.ink, AppColors.border),
      GkButtonVariant.text => (Colors.transparent, AppColors.primary, null),
      GkButtonVariant.danger => (Colors.transparent, AppColors.danger, null),
    };

    final child = Row(
      mainAxisSize: expand ? MainAxisSize.max : MainAxisSize.min,
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        if (icon != null) ...[
          Icon(icon, size: 18, color: fg),
          const SizedBox(width: 8),
        ],
        Flexible(
          child: Text(
            label,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: AppType.button.copyWith(color: fg),
          ),
        ),
      ],
    );

    return Material(
      color: bg,
      shape: StadiumBorder(
        side: border != null ? BorderSide(color: border) : BorderSide.none,
      ),
      child: InkWell(
        onTap: onPressed,
        customBorder: const StadiumBorder(),
        child: Container(
          constraints: const BoxConstraints(minHeight: 48),
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
          alignment: Alignment.center,
          child: child,
        ),
      ),
    );
  }
}
