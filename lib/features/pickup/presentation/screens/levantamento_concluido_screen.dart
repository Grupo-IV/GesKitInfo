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

/// S5 · Levantamento concluído.
class LevantamentoConcluidoScreen extends StatelessWidget {
  const LevantamentoConcluidoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  Widget build(BuildContext context) {
    return FutureBuilder(
      future: sl.get<RequestRepository>().byId(args.requestId),
      builder: (context, snap) {
        if (!snap.hasData) {
          return const Scaffold(backgroundColor: AppColors.primary, body: Center(child: GkLoading()));
        }
        final r = snap.data!.valueOrNull!;
        return _View(request: r);
      },
    );
  }
}

class _View extends StatelessWidget {
  const _View({required this.request});
  final LoanRequest request;

  @override
  Widget build(BuildContext context) {
    return GkSuccessView(
      title: 'Levantamento confirmado',
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GkDetailSection(rows: [
            ('Código do pedido', request.code),
            ('Devolução prevista', DatePt.dateTime(request.dueAt)),
            ('Local de devolução', 'DTI • Bloco A, Piso 1'),
            ('Técnico DTI', request.technicianName),
          ]),
          const SizedBox(height: 14),
          const GkBanner(
            tone: GkBannerTone.info,
            title: 'Nota de cuidados',
            message:
                'Transporte os equipamentos na bolsa de protecção, evite humidade e calor, e devolva-os com todos os cabos e acessórios no balcão do DTI até ao prazo indicado.',
          ),
          const SizedBox(height: 14),
          Container(
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: AppColors.borderStrong, style: BorderStyle.solid),
            ),
            child: Row(
              children: [
                const Icon(Icons.verified_user_outlined, color: AppColors.success, size: 18),
                const SizedBox(width: 8),
                Expanded(child: Text('Registo assinado digitalmente (não-repúdio).', style: Theme.of(context).textTheme.bodySmall)),
              ],
            ),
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
        GkButton(
          label: 'Voltar ao início',
          variant: GkButtonVariant.text,
          onPressed: () => Navigator.of(context).pushNamedAndRemoveUntil(
            AppRoutes.solicitanteShell,
            (route) => route.isFirst,
          ),
        ),
      ],
    );
  }
}
