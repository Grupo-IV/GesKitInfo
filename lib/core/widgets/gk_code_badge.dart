import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Distintivo de código grande e monoespaçado (ex.: "REP-0123"), com cópia para
/// a área de transferência. Partilhado pelos fluxos de repasse (S10) e de ajuda.
class GkCodeBadge extends StatelessWidget {
  const GkCodeBadge({
    super.key,
    required this.code,
    this.label,
    this.copyable = true,
  });

  final String code;
  final String? label;
  final bool copyable;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
      decoration: BoxDecoration(
        color: AppColors.primarySoft,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: AppColors.borderStrong),
      ),
      child: Column(
        children: [
          if (label != null) ...[
            Text(label!.toUpperCase(),
                style: AppType.caption.copyWith(
                  color: AppColors.primaryDark,
                  fontWeight: FontWeight.w600,
                  letterSpacing: 0.8,
                )),
            const SizedBox(height: 6),
          ],
          Text(
            code,
            textAlign: TextAlign.center,
            style: AppType.codeLarge.copyWith(color: AppColors.primaryDark, fontSize: 24),
          ),
          if (copyable) ...[
            const SizedBox(height: 8),
            TextButton.icon(
              onPressed: () {
                Clipboard.setData(ClipboardData(text: code));
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text('Código $code copiado.')),
                );
              },
              icon: const Icon(Icons.copy_rounded, size: 16, color: AppColors.primary),
              label: Text('Copiar código', style: AppType.caption.copyWith(color: AppColors.primary, fontWeight: FontWeight.w600)),
            ),
          ],
        ],
      ),
    );
  }
}
