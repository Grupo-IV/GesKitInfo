import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Item de navegação da barra flutuante.
class GkNavItem {
  const GkNavItem({required this.icon, required this.label});
  final IconData icon;
  final String label;
}

/// Barra de navegação flutuante (pill, sombra), com FAB central opcional.
///
/// Se [centerAction] for fornecido, insere-se um botão roxo elevado no meio
/// (padrão do solicitante: leitura de código).
class GkBottomNav extends StatelessWidget {
  const GkBottomNav({
    super.key,
    required this.items,
    required this.currentIndex,
    required this.onTap,
    this.centerAction,
    this.onCenterTap,
    this.centerTooltip,
  });

  final List<GkNavItem> items;
  final int currentIndex;
  final ValueChanged<int> onTap;
  final IconData? centerAction;
  final VoidCallback? onCenterTap;
  final String? centerTooltip;

  @override
  Widget build(BuildContext context) {
    final children = <Widget>[];
    final hasCenter = centerAction != null;
    final half = hasCenter ? (items.length / 2).ceil() : items.length;

    for (var i = 0; i < items.length; i++) {
      if (hasCenter && i == half) {
        children.add(_center(context));
      }
      children.add(_item(i));
    }

    return Material(
      color: AppColors.surface,
      elevation: 0,
      shape: StadiumBorder(
        side: const BorderSide(color: AppColors.border),
      ),
      shadowColor: AppColors.ink.withValues(alpha: 0.14),
      child: Container(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(9999),
          boxShadow: [
            BoxShadow(
              color: AppColors.ink.withValues(alpha: 0.14),
              blurRadius: 28,
              offset: const Offset(0, 12),
            ),
          ],
        ),
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: children,
        ),
      ),
    );
  }

  Widget _item(int i) {
    final selected = i == currentIndex;
    final color = selected ? AppColors.primary : AppColors.inkMuted;
    return Expanded(
      child: InkWell(
        onTap: () => onTap(i),
        borderRadius: BorderRadius.circular(16),
        child: Container(
          constraints: const BoxConstraints(minHeight: 44),
          padding: const EdgeInsets.symmetric(vertical: 2),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(items[i].icon, size: 20, color: color),
              const SizedBox(height: 2),
              Text(
                items[i].label,
                style: AppType.caption.copyWith(
                  color: color,
                  fontSize: 11,
                  height: 14 / 11,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _center(BuildContext context) {
    final btn = GestureDetector(
      onTap: onCenterTap,
      child: Container(
        width: 52,
        height: 52,
        margin: const EdgeInsets.symmetric(vertical: -14, horizontal: 6),
        decoration: BoxDecoration(
          color: AppColors.primary,
          shape: BoxShape.circle,
          boxShadow: [
            BoxShadow(
              color: AppColors.primary.withValues(alpha: 0.35),
              blurRadius: 16,
              offset: const Offset(0, 6),
            ),
          ],
        ),
        child: Icon(centerAction, color: Colors.white, size: 24),
      ),
    );
    return centerTooltip == null
        ? btn
        : Tooltip(message: centerTooltip!, child: btn);
  }
}
