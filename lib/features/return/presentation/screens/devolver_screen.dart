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

/// S8 · Devolver — disponibiliza o código do pedido para o DTI ler.
class DevolverScreen extends StatefulWidget {
  const DevolverScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<DevolverScreen> createState() => _DevolverScreenState();
}

class _DevolverScreenState extends State<DevolverScreen> {
  final _requests = sl.get<RequestRepository>();
  late Future<LoanRequest> _future;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _future = _requests.byId(widget.args.requestId).then((r) => r.valueOrNull!);
  }

  Future<void> _simulateReception(LoanRequest r) async {
    setState(() => _busy = true);
    final res = await _requests.receiveReturn(r.id, technicianName: 'Manuel Lopes');
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (_) => Navigator.of(context).pushReplacementNamed(
        AppRoutes.devolucaoRegistada,
        arguments: RequestArgs(r.id),
      ),
      err: (_) {},
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Devolver', subtitle: 'Apresente o código ao DTI'),
      body: FutureBuilder<LoanRequest>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final r = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const SizedBox(height: 8),
              Center(child: QrCodeView(data: r.code, caption: 'O técnico lê este código para receber')),
              const SizedBox(height: 20),
              const GkBanner(
                tone: GkBannerTone.info,
                message: 'A devolução é presencial no DTI. Apresente este código ao técnico para a recepção.',
              ),
              const SizedBox(height: 16),
              Text('Para a demonstração, pode simular a recepção pelo técnico:', style: AppType.caption),
              const SizedBox(height: 12),
              GkButton(
                label: _busy ? 'A registar…' : 'Simular recepção pelo DTI',
                onPressed: _busy ? null : () => _simulateReception(r),
              ),
            ],
          );
        },
      ),
    );
  }
}
