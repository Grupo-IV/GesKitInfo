import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Chip de estado (pill com fundo suave e texto forte).
///
/// Genérico por desenho: recebe cores explícitas, para não acoplar o núcleo
/// aos modelos de dados. Fábricas de conveniência mapeiam cada estado.
class GkStatusChip extends StatelessWidget {
  const GkStatusChip({
    super.key,
    required this.label,
    required this.foreground,
    required this.background,
    this.icon,
  });

  final String label;
  final Color foreground;
  final Color background;
  final IconData? icon;

  /// PENDENTE — roxo suave.
  factory GkStatusChip.pendente() => const GkStatusChip(
        label: 'PENDENTE',
        foreground: AppColors.primaryDark,
        background: AppColors.primarySoft,
      );

  /// DEVOLVIDO — verde.
  factory GkStatusChip.devolvido() => const GkStatusChip(
        label: 'DEVOLVIDO',
        foreground: AppColors.success,
        background: AppColors.successSoft,
      );

  /// REPASSADO — âmbar.
  factory GkStatusChip.repassado() => const GkStatusChip(
        label: 'REPASSADO',
        foreground: AppColors.warning,
        background: AppColors.warningSoft,
      );

  /// ARQUIVADO — cinza/neutro.
  factory GkStatusChip.arquivado() => const GkStatusChip(
        label: 'ARQUIVADO',
        foreground: AppColors.inkMuted,
        background: AppColors.surfaceAlt,
      );

  /// NORMAL — entrega dentro do prazo.
  factory GkStatusChip.normal() => const GkStatusChip(
        label: 'NORMAL',
        foreground: AppColors.success,
        background: AppColors.successSoft,
      );

  /// ATRASADA — entrega fora do prazo.
  factory GkStatusChip.atrasada() => const GkStatusChip(
        label: 'ATRASADA',
        foreground: AppColors.danger,
        background: AppColors.dangerSoft,
      );

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3),
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(9999),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          if (icon != null) ...[
            Icon(icon, size: 12, color: foreground),
            const SizedBox(width: 4),
          ],
          Text(
            label,
            style: AppType.caption.copyWith(
              color: foreground,
              fontWeight: FontWeight.w600,
              fontSize: 11,
              height: 14 / 11,
              letterSpacing: 0.2,
            ),
          ),
        ],
      ),
    );
  }
}
