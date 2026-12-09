import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Campo de texto com rótulo forte por cima e ícone opcional à esquerda.
class GkTextField extends StatelessWidget {
  const GkTextField({
    super.key,
    required this.label,
    this.hint,
    this.controller,
    this.icon,
    this.obscure = false,
    this.keyboardType,
    this.onChanged,
    this.maxLines = 1,
    this.errorText,
  });

  final String label;
  final String? hint;
  final TextEditingController? controller;
  final IconData? icon;
  final bool obscure;
  final TextInputType? keyboardType;
  final ValueChanged<String>? onChanged;
  final int maxLines;
  final String? errorText;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(label, style: AppType.label),
        const SizedBox(height: 6),
        TextField(
          controller: controller,
          obscureText: obscure,
          keyboardType: keyboardType,
          onChanged: onChanged,
          maxLines: obscure ? 1 : maxLines,
          style: AppType.body14,
          decoration: InputDecoration(
            hintText: hint,
            errorText: errorText,
            prefixIcon: icon != null
                ? Icon(icon, size: 18, color: AppColors.inkMuted)
                : null,
          ),
        ),
      ],
    );
  }
}
