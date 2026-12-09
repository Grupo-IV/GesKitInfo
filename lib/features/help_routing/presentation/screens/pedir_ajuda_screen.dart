import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_dropdown.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/mock/mock_seed.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/user.dart';
import '../../../../data/repositories/help_repository.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../state/app_scope.dart';

/// R1 · Pedir ajuda para devolver (funcionalidade avançada).
class PedirAjudaScreen extends StatefulWidget {
  const PedirAjudaScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<PedirAjudaScreen> createState() => _PedirAjudaScreenState();
}

class _PedirAjudaScreenState extends State<PedirAjudaScreen> {
  final _help = sl.get<HelpRepository>();
  late Future<LoanRequest> _future;
  User? _ajudador;
  bool _busy = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _future = sl.get<RequestRepository>().byId(widget.args.requestId).then((r) => r.valueOrNull!);
  }

  Future<void> _delegate(LoanRequest r) async {
    if (_ajudador == null) {
      setState(() => _error = 'Escolha um colega para ajudar.');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    final res = await _help.delegate(
      requestId: r.id,
      solicitante: AppScope.read(context).displayName,
      ajudador: _ajudador!.name,
    );
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (_) => Navigator.of(context).pushReplacementNamed(AppRoutes.ajudaRecebida, arguments: RequestArgs(r.id)),
      err: (msg) => setState(() => _error = msg),
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Pedir ajuda', subtitle: 'Roteamento de retransmissão'),
      body: FutureBuilder<LoanRequest>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final r = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const GkBanner(
                tone: GkBannerTone.info,
                title: 'Ajudador',
                message: 'Delegue a devolução a um colega. No máximo 1 Ajudador por pedido. A responsabilidade continua sua.',
              ),
              const SizedBox(height: 16),
              GkDropdown<User>(
                label: 'Escolher Ajudador',
                hint: 'Colega que vai devolver',
                icon: Icons.handshake_outlined,
                items: MockSeed.colegas(),
                value: _ajudador,
                itemLabel: (u) => '${u.name} • ${u.department}',
                onChanged: (u) => setState(() => _ajudador = u),
              ),
              if (_error != null) ...[
                const SizedBox(height: 12),
                GkBanner(message: _error!, tone: GkBannerTone.danger),
              ],
              const SizedBox(height: 16),
              Text('O Ajudador pode entregar ao DTI ou devolver-lhe os equipamentos.', style: AppType.caption),
              const SizedBox(height: 16),
              GkButton(label: _busy ? 'A enviar…' : 'Pedir ajuda', onPressed: _busy ? null : () => _delegate(r)),
            ],
          );
        },
      ),
    );
  }
}
