import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Linha de equipamento numa lista: ícone, nome, código e acção/estado.
///
/// Genérica por desenho (recebe primitivos), para não acoplar o núcleo ao
/// modelo de dados.
class GkEquipmentTile extends StatelessWidget {
  const GkEquipmentTile({
    super.key,
    required this.name,
    required this.code,
    this.subtitle,
    this.icon = Icons.devices_other_outlined,
    this.trailing,
    this.onTap,
  });

  final String name;
  final String code;
  final String? subtitle;
  final IconData icon;
  final Widget? trailing;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.border),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(12),
          child: Row(
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: AppColors.primarySoft,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Icon(icon, color: AppColors.primary, size: 22),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      name,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: AppType.label.copyWith(fontSize: 14, height: 20 / 14),
                    ),
                    const SizedBox(height: 2),
                    Row(
                      children: [
                        Text(code, style: AppType.code.copyWith(fontSize: 12, color: AppColors.inkMuted)),
                        if (subtitle != null) ...[
                          Text('  •  ', style: AppType.caption),
                          Flexible(
                            child: Text(
                              subtitle!,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: AppType.caption,
                            ),
                          ),
                        ],
                      ],
                    ),
                  ],
                ),
              ),
              if (trailing != null) ...[
                const SizedBox(width: 8),
                trailing!,
              ],
            ],
          ),
        ),
      ),
    );
  }
}
