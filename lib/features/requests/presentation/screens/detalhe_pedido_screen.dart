import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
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
import '../../../../core/widgets/gk_section_title.dart';
import '../../../../core/widgets/gk_timeline.dart';
import '../../../../data/models/equipment.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/request_status.dart';
import '../../../../data/models/tracking_event.dart';
import '../../../../data/repositories/equipment_repository.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../state/app_scope.dart';
import '../../../../state/app_state.dart';
import '../widgets/status_chip_helper.dart';

/// S7 · Detalhe do pedido (F7) — todas as variantes de estado.
class DetalhePedidoScreen extends StatefulWidget {
  const DetalhePedidoScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<DetalhePedidoScreen> createState() => _DetalhePedidoScreenState();
}

class _DetalhePedidoScreenState extends State<DetalhePedidoScreen> {
  final _requests = sl.get<RequestRepository>();
  final _equipments = sl.get<EquipmentRepository>();
  late Future<(LoanRequest, List<Equipment>)> _future;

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

  IconData _iconFor(TrackingKind k) => switch (k) {
        TrackingKind.registado => Icons.assignment_outlined,
        TrackingKind.levantado => Icons.how_to_reg_outlined,
        TrackingKind.repassado => Icons.sync_alt_rounded,
        TrackingKind.ajuda => Icons.handshake_outlined,
        TrackingKind.devolvido => Icons.check_circle_outline_rounded,
        TrackingKind.problema => Icons.report_gmailerrorred_outlined,
      };

  @override
  Widget build(BuildContext context) {
    final isTecnico = AppScope.of(context).profile == AppProfile.tecnico;
    return GkScreenScaffold(
      header: const GkHeader(title: 'Detalhe do pedido', subtitle: 'Rastreio e estado (F7)'),
      body: FutureBuilder<(LoanRequest, List<Equipment>)>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const Padding(padding: EdgeInsets.only(top: 48), child: GkLoading());
          final (r, eqs) = snap.data!;
          final now = AppClock.now();
          final delivery = deliveryChip(r, now);
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  Text(r.code, style: AppType.h1.copyWith(fontFamily: 'JetBrains Mono', fontSize: 22)),
                  const Spacer(),
                  statusChip(r.status),
                  if (delivery != null) ...[const SizedBox(width: 6), delivery],
                ],
              ),
              const SizedBox(height: 14),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Data/hora do pedido', value: DatePt.dateTime(r.createdAt)),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Técnico que registou', value: r.technicianName),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Responsável actual', value: r.responsible),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Devolução prevista', value: DatePt.dateTime(r.dueAt)),
                    if (r.transferredToName != null) ...[
                      const Divider(height: 18),
                      GkInfoRow(label: 'Repassado a', value: r.transferredToName!),
                    ],
                    if (r.returnedAt != null) ...[
                      const Divider(height: 18),
                      GkInfoRow(label: 'Devolvido em', value: DatePt.dateTime(r.returnedAt!)),
                      const Divider(height: 18),
                      GkInfoRow(label: 'Recebido por', value: r.receivedBy ?? '—'),
                    ],
                  ],
                ),
              ),
              const SizedBox(height: 20),
              GkSectionTitle(title: 'Equipamentos (${eqs.length})'),
              const SizedBox(height: 10),
              for (final eq in eqs)
                Padding(
                  padding: const EdgeInsets.only(bottom: 10),
                  child: GkEquipmentTile(
                    name: eq.name,
                    code: eq.code,
                    subtitle: eq.category,
                    icon: eq.icon,
                    trailing: const Icon(Icons.chevron_right_rounded, color: AppColors.inkMuted),
                    onTap: () => Navigator.of(context).pushNamed(
                      AppRoutes.detalheEquipamento,
                      arguments: EquipmentArgs(eq.code, requestId: r.id, consulta: true),
                    ),
                  ),
                ),
              const SizedBox(height: 10),
              const GkSectionTitle(title: 'Rastreio'),
              const SizedBox(height: 12),
              GkTimeline(
                entries: [
                  for (var i = 0; i < r.events.length; i++)
                    GkTimelineEntry(
                      title: r.events[i].title,
                      subtitle: '${r.events[i].description}\n${DatePt.dateTime(r.events[i].timestamp)}',
                      icon: _iconFor(r.events[i].kind),
                      highlight: i == r.events.length - 1,
                    ),
                ],
              ),
              const SizedBox(height: 16),
              ..._actions(context, r, isTecnico),
            ],
          );
        },
      ),
    );
  }

  List<Widget> _actions(BuildContext context, LoanRequest r, bool isTecnico) {
    final widgets = <Widget>[];
    void add(Widget w) => widgets..add(w)..add(const SizedBox(height: 10));

    if (isTecnico) {
      if (r.status == RequestStatus.pendente || r.status == RequestStatus.repassado) {
        add(GkButton(
          label: 'Receber equipamento',
          icon: Icons.inbox_outlined,
          onPressed: () => Navigator.of(context)
              .pushNamed(AppRoutes.conferirDevolucao, arguments: RequestArgs(r.id))
              .then((_) => setState(() => _future = _load())),
        ));
      }
    } else {
      if (r.status == RequestStatus.pendente) {
        add(GkButton(
          label: 'Devolver',
          icon: Icons.assignment_return_outlined,
          onPressed: () => Navigator.of(context)
              .pushNamed(AppRoutes.devolver, arguments: RequestArgs(r.id))
              .then((_) => setState(() => _future = _load())),
        ));
        add(GkButton(
          label: 'Repassar',
          icon: Icons.sync_alt_rounded,
          variant: GkButtonVariant.neutral,
          onPressed: () => Navigator.of(context)
              .pushNamed(AppRoutes.repassar, arguments: RequestArgs(r.id))
              .then((_) => setState(() => _future = _load())),
        ));
        add(GkButton(
          label: 'Pedir ajuda para devolver',
          icon: Icons.handshake_outlined,
          variant: GkButtonVariant.neutral,
          onPressed: () => Navigator.of(context)
              .pushNamed(AppRoutes.pedirAjuda, arguments: RequestArgs(r.id))
              .then((_) => setState(() => _future = _load())),
        ));
      }
    }
    if (widgets.isEmpty) {
      widgets.add(Text('Sem acções disponíveis para este estado.', style: AppType.caption));
    }
    return widgets;
  }
}
