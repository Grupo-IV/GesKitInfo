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

/// T4 / T4m · Comprovativo de levantamento (do técnico).
class ComprovativoScreen extends StatelessWidget {
  const ComprovativoScreen({super.key, required this.args});
  final ComprovativoArgs args;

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
          title: args.emNomeProprio ? 'Levantamento em nome próprio' : 'Comprovativo de levantamento',
          overline: 'Operação realizada com sucesso',
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkDetailSection(rows: [
                ('Solicitante', r.requesterName),
                ('Departamento', r.requesterDepartment),
                ('Código do pedido', r.code),
                ('Data/hora', DatePt.dateTime(AppClock.now())),
              ]),
              const SizedBox(height: 14),
              GkBanner(
                tone: GkBannerTone.success,
                message: args.emNomeProprio
                    ? 'Os equipamentos foram levantados em nome próprio pelo técnico.'
                    : 'O solicitante confirmou o levantamento. Responsabilidade registada (não-repúdio).',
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
