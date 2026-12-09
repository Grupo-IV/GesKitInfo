import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_equipment_tile.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/equipment.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/equipment_repository.dart';
import '../../../../data/repositories/request_repository.dart';

/// S2 · Confirmar levantamento (após ler o código do pedido).
class ConfirmarLevantamentoScreen extends StatefulWidget {
  const ConfirmarLevantamentoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<ConfirmarLevantamentoScreen> createState() => _ConfirmarLevantamentoScreenState();
}

class _ConfirmarLevantamentoScreenState extends State<ConfirmarLevantamentoScreen> {
  final _requests = sl.get<RequestRepository>();
  final _equipments = sl.get<EquipmentRepository>();
  late Future<(LoanRequest, List<Equipment>)> _future;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _future = _load();
  }

  Future<(LoanRequest, List<Equipment>)> _load() async {
    final r = (await _requests.byId(widget.args.requestId)).valueOrNull!;
    final all = await _equipments.all();
    final eqs = r.equipmentCodes
        .map((c) => all.firstWhere((e) => e.code == c,
            orElse: () => Equipment(code: c, name: c, category: '—')))
        .toList();
    return (r, eqs);
  }

  Future<void> _confirm(LoanRequest r) async {
    setState(() => _busy = true);
    final res = await _requests.confirmPickup(r.id);
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (_) => Navigator.of(context).pushNamedAndRemoveUntil(
        AppRoutes.levantamentoConcluido,
        (route) => route.settings.name == AppRoutes.solicitanteShell || route.isFirst,
        arguments: RequestArgs(r.id),
      ),
      err: (_) {},
    );
  }

  Future<void> _cancel() async {
    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Cancelar pedido?'),
        content: const Text('Esta acção devolve-o ao início sem confirmar o levantamento.'),
        actions: [
          TextButton(onPressed: () => Navigator.of(ctx).pop(false), child: const Text('Voltar')),
          TextButton(onPressed: () => Navigator.of(ctx).pop(true), child: const Text('Cancelar pedido')),
        ],
      ),
    );
    if (ok == true && mounted) Navigator.of(context).maybePop();
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Confirmar levantamento', subtitle: 'Verifique os equipamentos'),
      scrollable: false,
      body: FutureBuilder<(LoanRequest, List<Equipment>)>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final (r, eqs) = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkBanner(
                tone: GkBannerTone.info,
                title: 'Pedido ${r.code}',
                message: 'Registado por ${r.technicianName}. Confirme que recebeu todos os equipamentos.',
              ),
              const SizedBox(height: 16),
              Text('Equipamentos (${eqs.length})', style: AppType.h2.copyWith(fontSize: 16)),
              const SizedBox(height: 10),
              Expanded(
                child: ListView.separated(
                  itemCount: eqs.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 10),
                  itemBuilder: (context, i) => GkEquipmentTile(
                    name: eqs[i].name,
                    code: eqs[i].code,
                    subtitle: eqs[i].category,
                    icon: eqs[i].icon,
                    trailing: const Icon(Icons.chevron_right_rounded, color: Color(0xFF5A5670)),
                    onTap: () => Navigator.of(context).pushNamed(
                      AppRoutes.detalheEquipamento,
                      arguments: EquipmentArgs(eqs[i].code, requestId: r.id),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 8),
              GkButton(
                label: _busy ? 'A confirmar…' : 'Confirmar levantamento',
                onPressed: _busy ? null : () => _confirm(r),
              ),
              const SizedBox(height: 10),
              GkButton(label: 'Cancelar pedido', variant: GkButtonVariant.danger, onPressed: _busy ? null : _cancel),
            ],
          );
        },
      ),
    );
  }
}
