import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_success_view.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/request_repository.dart';

/// R4 / R4s · Ajuda concluída (DTI ou solicitante).
class AjudaConcluidaScreen extends StatelessWidget {
  const AjudaConcluidaScreen({super.key, required this.args});
  final HelpDeliveryArgs args;

  @override
  Widget build(BuildContext context) {
    final toDti = args.target == DeliveryTarget.dti;
    return FutureBuilder(
      future: sl.get<RequestRepository>().byId(args.requestId),
      builder: (context, snap) {
        if (!snap.hasData) {
          return const Scaffold(backgroundColor: AppColors.primary, body: Center(child: GkLoading()));
        }
        final LoanRequest r = snap.data!.valueOrNull!;
        return GkSuccessView(
          title: toDti ? 'Entregue ao DTI' : 'Devolvido ao solicitante',
          overline: 'Sucesso • Ajuda',
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkDetailSection(rows: [
                ('Pedido', r.code),
                ('Solicitante', r.requesterName),
                if (toDti) ('Estado final', r.status.label) else ('Estado', 'Devolvido ao solicitante'),
                ('Data / hora', DatePt.dateTime(AppClock.now())),
              ]),
              const SizedBox(height: 14),
              GkBanner(
                tone: GkBannerTone.success,
                message: toDti
                    ? 'O Ajudador entregou os equipamentos ao DTI em nome de ${r.requesterName}. Todos os eventos ficaram no rastreio.'
                    : 'Os equipamentos voltaram a ${r.requesterName}. A responsabilidade sempre foi do solicitante.',
              ),
            ],
          ),
          actions: [
            GkButton(
              label: 'Concluir',
              onPressed: () => Navigator.of(context).pushNamedAndRemoveUntil(
                AppRoutes.solicitanteShell,
                (route) => route.isFirst,
              ),
            ),
          ],
        );
      },
    );
  }
}
