import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

enum GkBannerTone { info, success, warning, danger, dark }

/// Faixa informativa (ícone + título + mensagem) com tons semânticos.
class GkBanner extends StatelessWidget {
  const GkBanner({
    super.key,
    required this.message,
    this.title,
    this.icon,
    this.tone = GkBannerTone.info,
    this.action,
  });

  final String message;
  final String? title;
  final IconData? icon;
  final GkBannerTone tone;
  final Widget? action;

  @override
  Widget build(BuildContext context) {
    final (bg, fg, defIcon) = switch (tone) {
      GkBannerTone.info => (AppColors.primarySoft, AppColors.primaryDark, Icons.info_outline_rounded),
      GkBannerTone.success => (AppColors.successSoft, AppColors.success, Icons.check_circle_outline_rounded),
      GkBannerTone.warning => (AppColors.warningSoft, AppColors.warning, Icons.warning_amber_rounded),
      GkBannerTone.danger => (AppColors.dangerSoft, AppColors.danger, Icons.error_outline_rounded),
      GkBannerTone.dark => (AppColors.primaryDark, Colors.white, Icons.notifications_active_outlined),
    };

    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: bg,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon ?? defIcon, size: 20, color: fg),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                if (title != null)
                  Text(
                    title!,
                    style: AppType.label.copyWith(
                      color: fg,
                      fontSize: 14,
                      height: 20 / 14,
                    ),
                  ),
                if (title != null) const SizedBox(height: 2),
                Text(
                  message,
                  style: AppType.caption.copyWith(color: fg),
                ),
                if (action != null) ...[
                  const SizedBox(height: 10),
                  action!,
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }
}
