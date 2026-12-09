import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/equipment.dart';
import '../../../../data/repositories/equipment_repository.dart';

/// S3 / S3c / S3t · Detalhe de equipamento.
class DetalheEquipamentoScreen extends StatelessWidget {
  const DetalheEquipamentoScreen({super.key, required this.args});
  final EquipmentArgs args;

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: GkHeader(
        title: 'Detalhe do equipamento',
        subtitle: args.consulta ? 'Consulta' : args.code,
      ),
      scrollable: false,
      body: FutureBuilder(
        future: sl.get<EquipmentRepository>().byCode(args.code),
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final eq = snap.data!.valueOrNull;
          if (eq == null) {
            return Center(child: Text('Equipamento não encontrado.', style: AppType.caption));
          }
          return _Content(eq: eq, args: args);
        },
      ),
    );
  }
}

class _Content extends StatelessWidget {
  const _Content({required this.eq, required this.args});
  final Equipment eq;
  final EquipmentArgs args;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Expanded(
          child: ListView(
            children: [
              Row(
                children: [
                  Container(
                    width: 64,
                    height: 64,
                    decoration: BoxDecoration(color: AppColors.primarySoft, borderRadius: BorderRadius.circular(16)),
                    child: Icon(eq.icon, color: AppColors.primary, size: 32),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(eq.name, style: AppType.h2),
                        const SizedBox(height: 4),
                        Text('${eq.code} • ${eq.category}', style: AppType.code.copyWith(fontSize: 12, color: AppColors.inkMuted)),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Código', value: eq.code),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Categoria', value: eq.category),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Nº de série', value: eq.serial.isEmpty ? '—' : eq.serial),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Estado', value: eq.condition),
                  ],
                ),
              ),
              if (eq.description.isNotEmpty) ...[
                const SizedBox(height: 16),
                Text('Descrição', style: AppType.label),
                const SizedBox(height: 6),
                Text(eq.description, style: AppType.body13),
              ],
            ],
          ),
        ),
        if (!args.consulta) ...[
          const SizedBox(height: 8),
          GkButton(
            label: 'Relatar problema',
            icon: Icons.report_gmailerrorred_outlined,
            variant: GkButtonVariant.neutral,
            onPressed: () => Navigator.of(context).pushNamed(
              AppRoutes.relatarProblema,
              arguments: ProblemArgs(eq.code, requestId: args.requestId, technicianView: args.technicianView),
            ),
          ),
        ],
      ],
    );
  }
}
