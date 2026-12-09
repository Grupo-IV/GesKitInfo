import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Título de secção, com acção opcional à direita (ex.: "Ver todos").
class GkSectionTitle extends StatelessWidget {
  const GkSectionTitle({
    super.key,
    required this.title,
    this.actionLabel,
    this.onAction,
  });

  final String title;
  final String? actionLabel;
  final VoidCallback? onAction;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Expanded(
          child: Text(
            title,
            style: AppType.h2.copyWith(fontSize: 16, height: 22 / 16),
          ),
        ),
        if (actionLabel != null)
          GestureDetector(
            onTap: onAction,
            child: Text(
              actionLabel!,
              style: AppType.label.copyWith(color: AppColors.primary),
            ),
          ),
      ],
    );
  }
}
