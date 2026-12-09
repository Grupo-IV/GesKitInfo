import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_empty_state.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/request_status.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../state/app_scope.dart';
import '../../../../state/app_state.dart';
import '../widgets/status_chip_helper.dart';

/// S6 / S6t · Meus pedidos (F6).
class MeusPedidosScreen extends StatefulWidget {
  const MeusPedidosScreen({super.key, this.inShell = false});
  final bool inShell;

  @override
  State<MeusPedidosScreen> createState() => _MeusPedidosScreenState();
}

class _MeusPedidosScreenState extends State<MeusPedidosScreen> {
  final _requests = sl.get<RequestRepository>();
  late Future<List<LoanRequest>> _future;
  _Filter _filter = _Filter.todos;

  @override
  void initState() {
    super.initState();
    _future = _requests.listForResponsible(AppScope.read(context).displayName);
  }

  void _reload() => setState(() => _future = _requests.listForResponsible(AppScope.read(context).displayName));

  @override
  Widget build(BuildContext context) {
    final isTecnico = AppScope.of(context).profile == AppProfile.tecnico;
    return GkScreenScaffold(
      reserveBottomSpace: widget.inShell,
      scrollable: false,
      header: GkHeader(
        title: 'Meus pedidos',
        subtitle: isTecnico ? 'Técnico DTI (F6)' : 'Histórico (F6)',
        showBack: !widget.inShell,
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: Row(
              children: [
                for (final f in _Filter.values)
                  Padding(
                    padding: const EdgeInsets.only(right: 8),
                    child: ChoiceChip(
                      label: Text(f.label),
                      selected: _filter == f,
                      onSelected: (_) => setState(() => _filter = f),
                      labelStyle: AppType.caption.copyWith(
                        color: _filter == f ? Colors.white : AppColors.ink,
                        fontWeight: FontWeight.w600,
                      ),
                      selectedColor: AppColors.primary,
                      backgroundColor: AppColors.surfaceAlt,
                      side: const BorderSide(color: AppColors.border),
                    ),
                  ),
              ],
            ),
          ),
          const SizedBox(height: 12),
          Expanded(
            child: FutureBuilder<List<LoanRequest>>(
              future: _future,
              builder: (context, snap) {
                if (!snap.hasData) return const GkLoading();
                final all = snap.data!;
                final list = all.where(_filter.matches).toList();
                if (list.isEmpty) {
                  return const GkEmptyState(title: 'Sem pedidos', message: 'Não há pedidos neste filtro.');
                }
                return ListView.separated(
                  itemCount: list.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 10),
                  itemBuilder: (context, i) => _PedidoCard(
                    request: list[i],
                    onTap: () => Navigator.of(context)
                        .pushNamed(AppRoutes.detalhePedido, arguments: RequestArgs(list[i].id))
                        .then((_) => _reload()),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}

enum _Filter {
  todos,
  pendentes,
  devolvidos,
  repassados;

  String get label => switch (this) {
        _Filter.todos => 'Todos',
        _Filter.pendentes => 'Pendentes',
        _Filter.devolvidos => 'Devolvidos',
        _Filter.repassados => 'Repassados',
      };

  bool matches(LoanRequest r) => switch (this) {
        _Filter.todos => true,
        _Filter.pendentes => r.status == RequestStatus.pendente,
        _Filter.devolvidos => r.status == RequestStatus.devolvido || r.status == RequestStatus.arquivado,
        _Filter.repassados => r.status == RequestStatus.repassado,
      };
}

class _PedidoCard extends StatelessWidget {
  const _PedidoCard({required this.request, required this.onTap});
  final LoanRequest request;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final now = AppClock.now();
    final delivery = deliveryChip(request, now);
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16), side: const BorderSide(color: AppColors.border)),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Row(
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(color: AppColors.primarySoft, borderRadius: BorderRadius.circular(12)),
                child: const Icon(Icons.inventory_2_outlined, color: AppColors.primary, size: 22),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(request.summary, maxLines: 1, overflow: TextOverflow.ellipsis, style: AppType.label.copyWith(fontSize: 14)),
                    const SizedBox(height: 3),
                    Text('${request.code} • ${DatePt.date(request.createdAt)}', style: AppType.caption),
                  ],
                ),
              ),
              const SizedBox(width: 8),
              Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  statusChip(request.status),
                  if (delivery != null) ...[
                    const SizedBox(height: 4),
                    delivery,
                  ],
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
