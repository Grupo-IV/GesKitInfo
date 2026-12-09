import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Um ponto na linha temporal de rastreio do pedido.
class GkTimelineEntry {
  const GkTimelineEntry({
    required this.title,
    required this.subtitle,
    this.icon = Icons.circle,
    this.highlight = false,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final bool highlight;
}

/// Linha temporal vertical (rastreio F7): registado → levantado → repassado →
/// ajuda → devolvido.
class GkTimeline extends StatelessWidget {
  const GkTimeline({super.key, required this.entries});

  final List<GkTimelineEntry> entries;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        for (var i = 0; i < entries.length; i++)
          _row(entries[i], isLast: i == entries.length - 1),
      ],
    );
  }

  Widget _row(GkTimelineEntry e, {required bool isLast}) {
    final dotColor = e.highlight ? AppColors.primary : AppColors.borderStrong;
    return IntrinsicHeight(
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Column(
            children: [
              Container(
                width: 28,
                height: 28,
                decoration: BoxDecoration(
                  color: e.highlight ? AppColors.primarySoft : AppColors.surfaceAlt,
                  shape: BoxShape.circle,
                  border: Border.all(color: dotColor),
                ),
                child: Icon(e.icon, size: 15, color: dotColor == AppColors.borderStrong ? AppColors.inkMuted : AppColors.primary),
              ),
              if (!isLast)
                Expanded(
                  child: Container(width: 2, color: AppColors.border),
                ),
            ],
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Padding(
              padding: EdgeInsets.only(bottom: isLast ? 0 : 16, top: 3),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(e.title, style: AppType.label.copyWith(fontSize: 14, height: 20 / 14)),
                  const SizedBox(height: 2),
                  Text(e.subtitle, style: AppType.caption),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}
