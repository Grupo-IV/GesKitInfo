import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_success_view.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/request_repository.dart';

/// S5r · Repasse recebido (destinatário).
class RepasseRecebidoScreen extends StatelessWidget {
  const RepasseRecebidoScreen({super.key, required this.args});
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
          title: 'Repasse recebido',
          overline: 'Sucesso • Levantamento',
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkDetailSection(rows: [
                ('Pedido', r.code),
                ('Responsável agora', r.responsible),
                ('Devolução prevista', DatePt.dateTime(r.dueAt)),
                ('Data / hora', DatePt.dateTime(AppClock.now())),
              ]),
              const SizedBox(height: 14),
              const GkBanner(
                tone: GkBannerTone.success,
                message: 'Assumiu a responsabilidade de devolução dos equipamentos ao DTI.',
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
