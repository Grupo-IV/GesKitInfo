import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_equipment_tile.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_status_chip.dart';
import '../../../../data/models/delivery_status.dart';
import '../../../../data/models/equipment.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/repositories/equipment_repository.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../state/app_scope.dart';

/// T5 · Conferir devolução (NORMAL/ATRASADA) antes de registar a recepção.
class ConferirDevolucaoScreen extends StatefulWidget {
  const ConferirDevolucaoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<ConferirDevolucaoScreen> createState() => _ConferirDevolucaoScreenState();
}

class _ConferirDevolucaoScreenState extends State<ConferirDevolucaoScreen> {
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
        .map((c) => all.firstWhere((e) => e.code == c, orElse: () => Equipment(code: c, name: c, category: '—')))
        .toList();
    return (r, eqs);
  }

  Future<void> _receive(LoanRequest r) async {
    setState(() => _busy = true);
    final tech = AppScope.read(context).displayName;
    final res = await _requests.receiveReturn(r.id, technicianName: tech);
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (_) => Navigator.of(context).pushReplacementNamed(
        AppRoutes.recepcaoConcluida,
        arguments: RequestArgs(r.id),
      ),
      err: (_) {},
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Conferir devolução', subtitle: 'Recepção de equipamentos'),
      scrollable: false,
      body: FutureBuilder<(LoanRequest, List<Equipment>)>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final (r, eqs) = snap.data!;
          final atrasada = r.deliveryStatusAt(AppClock.now()) == DeliveryStatus.atrasada;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkCard(
                child: Column(
                  children: [
                    Row(
                      children: [
                        Expanded(child: Text('Pedido ${r.code}', style: AppType.h2.copyWith(fontSize: 16))),
                        atrasada ? GkStatusChip.atrasada() : GkStatusChip.normal(),
                      ],
                    ),
                    const Divider(height: 20),
                    GkInfoRow(label: 'Solicitante', value: r.requesterName),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Departamento', value: r.requesterDepartment),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Data/hora do pedido', value: DatePt.dateTime(r.createdAt)),
                  ],
                ),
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
                      arguments: EquipmentArgs(eqs[i].code, requestId: r.id, technicianView: true),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 8),
              GkButton(
                label: _busy ? 'A registar…' : 'Registar recepção',
                onPressed: _busy ? null : () => _receive(r),
              ),
            ],
          );
        },
      ),
    );
  }
}
