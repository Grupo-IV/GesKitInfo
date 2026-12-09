import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_avatar.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_section_title.dart';
import '../../../../core/widgets/gk_status_chip.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../data/models/delivery_status.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/request_status.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../services/location_service.dart';
import '../../../../state/app_scope.dart';

/// T1 · Início do técnico DTI.
class InicioTecnicoScreen extends StatefulWidget {
  const InicioTecnicoScreen({super.key});

  @override
  State<InicioTecnicoScreen> createState() => _InicioTecnicoScreenState();
}

class _InicioTecnicoScreenState extends State<InicioTecnicoScreen> {
  final _requests = sl.get<RequestRepository>();
  late Future<List<LoanRequest>> _future;

  @override
  void initState() {
    super.initState();
    _future = _requests.listForResponsible(AppScope.read(context).displayName);
  }

  void _reload() => setState(() => _future = _requests.listForResponsible(AppScope.read(context).displayName));

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final location = sl.get<LocationService>();

    return GkScreenScaffold(
      reserveBottomSpace: true,
      header: Padding(
        padding: const EdgeInsets.fromLTRB(16, 18, 16, 22),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 36,
                  height: 36,
                  decoration: const BoxDecoration(color: AppColors.onPrimarySoft, shape: BoxShape.circle),
                  child: const Icon(Icons.badge_outlined, color: Colors.white, size: 18),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Balcão', style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.85), fontSize: 11, fontWeight: FontWeight.w600)),
                      Text(location.currentLabel(), maxLines: 1, overflow: TextOverflow.ellipsis, style: AppType.label.copyWith(color: Colors.white, fontSize: 14)),
                    ],
                  ),
                ),
                GestureDetector(
                  onTap: () => Navigator.of(context).pushNamed(AppRoutes.perfil),
                  child: GkAvatar(initials: state.initials.isEmpty ? '?' : state.initials, background: Colors.white.withValues(alpha: 0.18), foreground: Colors.white),
                ),
              ],
            ),
            const SizedBox(height: 14),
            Text('Olá, ${state.displayName}', style: AppType.h1.copyWith(color: Colors.white, fontSize: 24, height: 30 / 24, letterSpacing: -0.25)),
            Text('Atendimento no DTI', style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.9))),
          ],
        ),
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text('Acções rápidas', style: AppType.h2.copyWith(fontSize: 16)),
          const SizedBox(height: 12),
          Row(
            children: [
              _Action(icon: Icons.add_box_outlined, label: 'Registar pedido', onTap: () => Navigator.of(context).pushNamed(AppRoutes.comporPedido).then((_) => _reload())),
              const SizedBox(width: 10),
              _Action(icon: Icons.inbox_outlined, label: 'Receber', onTap: () => Navigator.of(context).pushNamed(AppRoutes.scan, arguments: const ScanArgs(mode: ScanMode.receber)).then((_) => _reload())),
              const SizedBox(width: 10),
              _Action(icon: Icons.place_outlined, label: 'Locais', onTap: () => Navigator.of(context).pushNamed(AppRoutes.locais)),
            ],
          ),
          const SizedBox(height: 20),
          GkSectionTitle(title: 'Pedidos recentes', actionLabel: 'Ver todos', onAction: () => Navigator.of(context).pushNamed(AppRoutes.meusPedidos)),
          const SizedBox(height: 10),
          FutureBuilder<List<LoanRequest>>(
            future: _future,
            builder: (context, snap) {
              if (!snap.hasData) return const Padding(padding: EdgeInsets.only(top: 32), child: GkLoading());
              final reqs = snap.data!;
              if (reqs.isEmpty) return Text('Sem pedidos.', style: AppType.caption);
              return Column(
                children: [
                  for (final r in reqs)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 10),
                      child: _RequestRow(
                        request: r,
                        onTap: () => Navigator.of(context).pushNamed(AppRoutes.detalhePedido, arguments: RequestArgs(r.id)).then((_) => _reload()),
                      ),
                    ),
                ],
              );
            },
          ),
        ],
      ),
    );
  }
}

class _Action extends StatelessWidget {
  const _Action({required this.icon, required this.label, required this.onTap});
  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Material(
        color: AppColors.surfaceAlt,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12), side: const BorderSide(color: AppColors.border)),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 6),
            child: Column(
              children: [
                Icon(icon, color: AppColors.primary, size: 22),
                const SizedBox(height: 6),
                Text(label, textAlign: TextAlign.center, style: AppType.caption.copyWith(fontWeight: FontWeight.w600, color: AppColors.ink)),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _RequestRow extends StatelessWidget {
  const _RequestRow({required this.request, required this.onTap});
  final LoanRequest request;
  final VoidCallback onTap;

  GkStatusChip _chip() => switch (request.status) {
        RequestStatus.pendente => GkStatusChip.pendente(),
        RequestStatus.devolvido => GkStatusChip.devolvido(),
        RequestStatus.repassado => GkStatusChip.repassado(),
        RequestStatus.arquivado => GkStatusChip.arquivado(),
      };

  @override
  Widget build(BuildContext context) {
    final atrasada = request.isActive && request.deliveryStatusAt(AppClock.now()) == DeliveryStatus.atrasada;
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16), side: const BorderSide(color: AppColors.border)),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(12),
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
                    const SizedBox(height: 2),
                    Text('${request.code} • ${request.requesterName}', style: AppType.caption, maxLines: 1, overflow: TextOverflow.ellipsis),
                  ],
                ),
              ),
              const SizedBox(width: 8),
              atrasada ? GkStatusChip.atrasada() : _chip(),
            ],
          ),
        ),
      ),
    );
  }
}
