import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_code_badge.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/help_repository.dart';
import '../../../../data/repositories/request_repository.dart';

/// R3 / R3s · Entrega em nome (ao DTI ou de volta ao solicitante).
class EntregaEmNomeScreen extends StatefulWidget {
  const EntregaEmNomeScreen({super.key, required this.args});
  final HelpDeliveryArgs args;

  @override
  State<EntregaEmNomeScreen> createState() => _EntregaEmNomeScreenState();
}

class _EntregaEmNomeScreenState extends State<EntregaEmNomeScreen> {
  final _help = sl.get<HelpRepository>();
  late Future<LoanRequest> _future;
  bool _busy = false;

  bool get _toDti => widget.args.target == DeliveryTarget.dti;

  @override
  void initState() {
    super.initState();
    _future = sl.get<RequestRepository>().byId(widget.args.requestId).then((r) => r.valueOrNull!);
  }

  Future<void> _confirm(LoanRequest r) async {
    setState(() => _busy = true);
    if (_toDti) {
      await _help.deliverToDti(r.id, technicianName: 'Manuel Lopes');
    } else {
      await _help.returnToSolicitante(r.id);
    }
    if (!mounted) return;
    setState(() => _busy = false);
    Navigator.of(context).pushReplacementNamed(
      AppRoutes.ajudaConcluida,
      arguments: HelpDeliveryArgs(r.id, target: widget.args.target),
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: GkHeader(
        title: _toDti ? 'Entregar ao DTI' : 'Devolver ao solicitante',
        subtitle: 'Em nome do solicitante',
      ),
      body: FutureBuilder<LoanRequest>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final r = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const SizedBox(height: 8),
              GkCodeBadge(code: r.code, label: _toDti ? 'Apresentar ao DTI' : 'Confirmar com o solicitante'),
              const SizedBox(height: 16),
              GkBanner(
                tone: GkBannerTone.info,
                message: _toDti
                    ? 'Apresente este código ao técnico do DTI para a recepção em nome de ${r.requesterName}.'
                    : 'Não conseguiu entregar ao DTI? Devolva os equipamentos a ${r.requesterName}.',
              ),
              const SizedBox(height: 16),
              Text('Para a demonstração, confirme a entrega:', style: AppType.caption),
              const SizedBox(height: 12),
              GkButton(
                label: _busy
                    ? 'A registar…'
                    : (_toDti ? 'Simular recepção pelo DTI' : 'Confirmar devolução ao solicitante'),
                onPressed: _busy ? null : () => _confirm(r),
              ),
            ],
          );
        },
      ),
    );
  }
}
