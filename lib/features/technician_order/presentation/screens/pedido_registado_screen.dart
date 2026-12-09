import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/qr_code_view.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/request_repository.dart';

/// T3 · Pedido registado (QR) — apresentar ao solicitante para leitura.
class PedidoRegistadoScreen extends StatelessWidget {
  const PedidoRegistadoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Pedido registado', subtitle: 'Apresente o código ao solicitante'),
      body: FutureBuilder(
        future: sl.get<RequestRepository>().byId(args.requestId),
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final LoanRequest r = snap.data!.valueOrNull!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const SizedBox(height: 8),
              Center(child: QrCodeView(data: r.code, caption: 'Leitura ou introdução manual')),
              const SizedBox(height: 20),
              GkBanner(
                tone: GkBannerTone.info,
                title: 'Equipamentos: ${r.equipmentCodes.length}',
                message: 'O solicitante lê este código em "Levantar" para confirmar o levantamento.',
              ),
              const SizedBox(height: 16),
              Text('Enquanto não houver registo de levantamento, pode ainda:', style: AppType.caption),
              const SizedBox(height: 12),
              GkButton(
                label: 'Comprovativo (solicitante confirmou)',
                onPressed: () => Navigator.of(context).pushReplacementNamed(
                  AppRoutes.comprovativo,
                  arguments: ComprovativoArgs(r.id),
                ),
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Adicionar mais equipamentos',
                variant: GkButtonVariant.neutral,
                onPressed: () => Navigator.of(context).maybePop(),
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Levantar em nome próprio',
                variant: GkButtonVariant.neutral,
                onPressed: () => Navigator.of(context).pushReplacementNamed(
                  AppRoutes.comprovativo,
                  arguments: ComprovativoArgs(r.id, emNomeProprio: true),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
