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
import '../../../../data/models/request_status.dart';
import '../../../../data/repositories/request_repository.dart';

/// T6 · Recepção concluída — "Recepção realizada com sucesso."
class RecepcaoConcluidaScreen extends StatelessWidget {
  const RecepcaoConcluidaScreen({super.key, required this.args});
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
        final arquivado = r.status == RequestStatus.arquivado;
        return GkSuccessView(
          title: 'Recepção realizada com sucesso',
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkDetailSection(rows: [
                ('Código do pedido', r.code),
                ('Solicitante', r.requesterName),
                ('Recebido por', r.receivedBy ?? '—'),
                ('Data/hora', DatePt.dateTime(r.returnedAt ?? AppClock.now())),
                ('Estado final', r.status.label),
              ]),
              const SizedBox(height: 14),
              GkBanner(
                tone: GkBannerTone.success,
                message: arquivado
                    ? 'O pedido tinha sido repassado: passou a ARQUIVADO.'
                    : 'Equipamentos recebidos no DTI. O pedido passou a DEVOLVIDO.',
              ),
            ],
          ),
          actions: [
            GkButton(
              label: 'Concluir',
              onPressed: () => Navigator.of(context).pushNamedAndRemoveUntil(
                AppRoutes.tecnicoShell,
                (route) => route.isFirst,
              ),
            ),
          ],
        );
      },
    );
  }
}
