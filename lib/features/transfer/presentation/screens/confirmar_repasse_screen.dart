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
import '../../../../data/repositories/transfer_repository.dart';

/// S2r · Confirmar repasse (destinatário) — verificar equipamentos recebidos.
class ConfirmarRepasseScreen extends StatefulWidget {
  const ConfirmarRepasseScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<ConfirmarRepasseScreen> createState() => _ConfirmarRepasseScreenState();
}

class _ConfirmarRepasseScreenState extends State<ConfirmarRepasseScreen> {
  final _requests = sl.get<RequestRepository>();
  final _equipments = sl.get<EquipmentRepository>();
  final _transfers = sl.get<TransferRepository>();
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
        .map((c) => all.firstWhere((e) => e.code == c, orElse: () => Equipment(code: c, name: c, category: '—')))
        .toList();
    return (r, eqs);
  }

  Future<void> _confirm(LoanRequest r) async {
    setState(() => _busy = true);
    // Se existir um código de repasse associado, confirma a transferência.
    await _transfers.confirmTransfer('RP-${r.id}');
    if (!mounted) return;
    setState(() => _busy = false);
    Navigator.of(context).pushReplacementNamed(AppRoutes.repasseRecebido, arguments: RequestArgs(r.id));
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Confirmar repasse', subtitle: 'Destinatário'),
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
                message: 'Verifique se os equipamentos recebidos são exactamente os solicitados antes de confirmar.',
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
                  ),
                ),
              ),
              const SizedBox(height: 8),
              GkButton(label: _busy ? 'A confirmar…' : 'Confirmar levantamento', onPressed: _busy ? null : () => _confirm(r)),
              const SizedBox(height: 10),
              GkButton(label: 'Cancelar', variant: GkButtonVariant.text, onPressed: _busy ? null : () => Navigator.of(context).maybePop()),
            ],
          );
        },
      ),
    );
  }
}
