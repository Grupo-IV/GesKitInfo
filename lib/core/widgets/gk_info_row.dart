import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Linha "rótulo → valor" para painéis de detalhe.
class GkInfoRow extends StatelessWidget {
  const GkInfoRow({
    super.key,
    required this.label,
    required this.value,
    this.icon,
    this.valueStyle,
  });

  final String label;
  final String value;
  final IconData? icon;
  final TextStyle? valueStyle;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (icon != null) ...[
            Icon(icon, size: 18, color: AppColors.inkMuted),
            const SizedBox(width: 10),
          ],
          Expanded(
            flex: 4,
            child: Text(label, style: AppType.caption),
          ),
          const SizedBox(width: 12),
          Expanded(
            flex: 5,
            child: Text(
              value,
              textAlign: TextAlign.right,
              style: valueStyle ?? AppType.captionStrong.copyWith(fontSize: 13),
            ),
          ),
        ],
      ),
    );
  }
}
