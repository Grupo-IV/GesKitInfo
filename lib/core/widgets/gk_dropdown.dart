import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Campo de selecção (dropdown) com rótulo forte por cima.
class GkDropdown<T> extends StatelessWidget {
  const GkDropdown({
    super.key,
    required this.label,
    required this.items,
    required this.value,
    required this.onChanged,
    this.hint,
    this.icon,
    this.itemLabel,
  });

  final String label;
  final List<T> items;
  final T? value;
  final ValueChanged<T?> onChanged;
  final String? hint;
  final IconData? icon;
  final String Function(T)? itemLabel;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(label, style: AppType.label),
        const SizedBox(height: 6),
        DropdownButtonFormField<T>(
          initialValue: value,
          isExpanded: true,
          hint: hint != null
              ? Text(hint!, style: AppType.body14.copyWith(color: AppColors.inkMuted))
              : null,
          icon: const Icon(Icons.expand_more_rounded, color: AppColors.inkMuted),
          style: AppType.body14,
          decoration: InputDecoration(
            prefixIcon: icon != null
                ? Icon(icon, size: 18, color: AppColors.inkMuted)
                : null,
          ),
          items: items
              .map((e) => DropdownMenuItem<T>(
                    value: e,
                    child: Text(
                      itemLabel != null ? itemLabel!(e) : e.toString(),
                      overflow: TextOverflow.ellipsis,
                    ),
                  ))
              .toList(),
          onChanged: onChanged,
        ),
      ],
    );
  }
}
