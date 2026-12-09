import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/request_repository.dart';

/// R2 · Ajuda recebida (vista do Ajudador).
class AjudaRecebidaScreen extends StatelessWidget {
  const AjudaRecebidaScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Ajuda recebida', subtitle: 'É o Ajudador deste pedido'),
      body: FutureBuilder(
        future: sl.get<RequestRepository>().byId(args.requestId),
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final LoanRequest r = snap.data!.valueOrNull!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkBanner(
                tone: GkBannerTone.info,
                title: 'Pedido ${r.code}',
                message: 'Aceitou ajudar ${r.requesterName} a devolver os equipamentos. Pode entregar ao DTI ou devolver ao solicitante.',
              ),
              const SizedBox(height: 16),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Solicitante', value: r.requesterName),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Equipamentos', value: '${r.equipmentCodes.length}'),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Resumo', value: r.summary),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              Text('Como pretende concluir a ajuda?', style: AppType.label),
              const SizedBox(height: 12),
              GkButton(
                label: 'Entregar ao DTI',
                icon: Icons.business_outlined,
                onPressed: () => Navigator.of(context).pushNamed(
                  AppRoutes.entregaEmNome,
                  arguments: HelpDeliveryArgs(r.id, target: DeliveryTarget.dti),
                ),
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Devolver ao solicitante',
                icon: Icons.person_outline_rounded,
                variant: GkButtonVariant.neutral,
                onPressed: () => Navigator.of(context).pushNamed(
                  AppRoutes.entregaEmNome,
                  arguments: HelpDeliveryArgs(r.id, target: DeliveryTarget.solicitante),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
