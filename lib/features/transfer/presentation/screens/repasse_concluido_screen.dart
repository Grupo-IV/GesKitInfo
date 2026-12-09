import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_success_view.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/request_repository.dart';

/// S13 · Repasse concluído.
class RepasseConcluidoScreen extends StatelessWidget {
  const RepasseConcluidoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  Widget build(BuildContext context) {
    return FutureBuilder(
      future: sl.get<RequestRepository>().byId(args.requestId),
      builder: (context, snap) {
        if (!snap.hasData) {
          return const Scaffold(backgroundColor: AppColors.primary, body: Center(child: GkLoading()));
        }
        final LoanRequest r = snap.data!.valueOrNull!;
        return GkSuccessView(
          title: 'Repasse concluído',
          overline: 'Sucesso • Repasse',
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkDetailSection(rows: [
                ('Pedido', r.code),
                ('Novo estado', r.status.label),
                ('Recebido por', r.transferredToName ?? r.responsible),
                ('Data / hora', DatePt.dateTime(r.transferredAt ?? DateTime.now())),
              ]),
              const SizedBox(height: 14),
              GkBanner(
                tone: GkBannerTone.success,
                message:
                    'A responsabilidade de devolução foi transferida para ${r.transferredToName ?? r.responsible}. O pedido continua visível no seu histórico.',
              ),
            ],
          ),
          actions: [
            GkButton(
              label: 'Ver os meus pedidos',
              onPressed: () => Navigator.of(context).pushNamedAndRemoveUntil(
                AppRoutes.meusPedidos,
                (route) => route.settings.name == AppRoutes.solicitanteShell || route.isFirst,
              ),
            ),
          ],
        );
      },
    );
  }
}
