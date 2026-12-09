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
import '../../../../data/models/delivery_status.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../services/location_service.dart';
import '../../../../state/app_scope.dart';

/// S1 · Início do solicitante.
class InicioSolicitanteScreen extends StatefulWidget {
  const InicioSolicitanteScreen({super.key});

  @override
  State<InicioSolicitanteScreen> createState() => _InicioSolicitanteScreenState();
}

class _InicioSolicitanteScreenState extends State<InicioSolicitanteScreen> {
  final _requests = sl.get<RequestRepository>();
  late Future<List<LoanRequest>> _future;

  @override
  void initState() {
    super.initState();
    _future = _load();
  }

  Future<List<LoanRequest>> _load() async {
    final state = AppScope.read(context);
    final all = await _requests.listForResponsible(state.displayName);
    return all.where((r) => r.isActive).toList();
  }

  void _reload() => setState(() => _future = _load());

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final location = sl.get<LocationService>();

    return GkScreenScaffold(
      reserveBottomSpace: true,
      header: _Header(
        name: state.displayName,
        initials: state.initials,
        locationLabel: location.currentLabel(),
      ),
      body: FutureBuilder<List<LoanRequest>>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) {
            return const Padding(padding: EdgeInsets.only(top: 64), child: GkLoading());
          }
          final pending = snap.data!;
          final now = AppClock.now();
          final atrasados = pending.where((r) => r.deliveryStatusAt(now) == DeliveryStatus.atrasada).toList();

          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (location.isAtDti && pending.isNotEmpty)
                _LembreteCard(onVerPedidos: () => Navigator.of(context).pushNamed(AppRoutes.meusPedidos)),
              if (location.isAtDti && pending.isNotEmpty) const SizedBox(height: 20),
              Text('Acções rápidas', style: AppType.h2.copyWith(fontSize: 16)),
              const SizedBox(height: 12),
              Row(
                children: [
                  _QuickAction(
                    icon: Icons.qr_code_scanner_rounded,
                    label: 'Levantar',
                    onTap: () => Navigator.of(context).pushNamed(
                      AppRoutes.scan,
                      arguments: const ScanArgs(mode: ScanMode.levantar),
                    ),
                  ),
                  const SizedBox(width: 10),
                  _QuickAction(
                    icon: Icons.receipt_long_outlined,
                    label: 'Meus pedidos',
                    onTap: () => Navigator.of(context).pushNamed(AppRoutes.meusPedidos),
                  ),
                  const SizedBox(width: 10),
                  _QuickAction(
                    icon: Icons.sync_alt_rounded,
                    label: 'Receber repasse',
                    onTap: () => Navigator.of(context).pushNamed(
                      AppRoutes.scan,
                      arguments: const ScanArgs(mode: ScanMode.repasse),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 20),
              for (final r in atrasados) ...[
                _AtrasadaCard(
                  request: r,
                  onTap: () => Navigator.of(context)
                      .pushNamed(AppRoutes.detalhePedido, arguments: RequestArgs(r.id))
                      .then((_) => _reload()),
                ),
                const SizedBox(height: 20),
              ],
              GkSectionTitle(
                title: 'Pedidos pendentes',
                actionLabel: 'Ver todos',
                onAction: () => Navigator.of(context).pushNamed(AppRoutes.meusPedidos),
              ),
              const SizedBox(height: 12),
              if (pending.isEmpty)
                Text('Sem pedidos pendentes.', style: AppType.caption)
              else
                _PendingGrid(
                  requests: pending,
                  onTap: (r) => Navigator.of(context)
                      .pushNamed(AppRoutes.detalhePedido, arguments: RequestArgs(r.id))
                      .then((_) => _reload()),
                ),
            ],
          );
        },
      ),
    );
  }
}

class _Header extends StatelessWidget {
  const _Header({required this.name, required this.initials, required this.locationLabel});
  final String name;
  final String initials;
  final String locationLabel;

  @override
  Widget build(BuildContext context) {
    return Padding(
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
                child: const Icon(Icons.place_outlined, color: Colors.white, size: 18),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Local detectado',
                        style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.85), fontSize: 11, fontWeight: FontWeight.w600)),
                    Text(locationLabel,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: AppType.label.copyWith(color: Colors.white, fontSize: 14, height: 20 / 14)),
                  ],
                ),
              ),
              IconButton(
                onPressed: () => Navigator.of(context).pushNamed(AppRoutes.lembretes),
                icon: const Icon(Icons.notifications_none_rounded, color: Colors.white),
                tooltip: 'Alertas',
              ),
              GestureDetector(
                onTap: () => Navigator.of(context).pushNamed(AppRoutes.perfil),
                child: GkAvatar(
                  initials: initials.isEmpty ? '?' : initials,
                  background: Colors.white.withValues(alpha: 0.18),
                  foreground: Colors.white,
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          Text('Olá, $name',
              style: AppType.h1.copyWith(color: Colors.white, fontSize: 24, height: 30 / 24, letterSpacing: -0.25)),
          Text('Equipamentos por devolver no seu nome',
              style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.9))),
        ],
      ),
    );
  }
}

class _LembreteCard extends StatelessWidget {
  const _LembreteCard({required this.onVerPedidos});
  final VoidCallback onVerPedidos;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(color: AppColors.primary, borderRadius: BorderRadius.circular(16)),
      child: Row(
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('Lembrete F4 • Está no DTI',
                    style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.9), fontWeight: FontWeight.w600)),
                const SizedBox(height: 6),
                Text('Tem equipamentos por devolver', style: AppType.h2.copyWith(color: Colors.white, fontSize: 16)),
                const SizedBox(height: 10),
                GestureDetector(
                  onTap: onVerPedidos,
                  child: Container(
                    padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                    decoration: BoxDecoration(color: AppColors.accent, borderRadius: BorderRadius.circular(9999)),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        const Icon(Icons.reply_rounded, size: 16, color: AppColors.ink),
                        const SizedBox(width: 6),
                        Text('Ver pedidos', style: AppType.label.copyWith(fontSize: 13)),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
          Container(
            width: 64,
            height: 64,
            decoration: BoxDecoration(color: Colors.white.withValues(alpha: 0.14), borderRadius: BorderRadius.circular(14)),
            child: const Icon(Icons.inventory_2_outlined, color: Colors.white, size: 32),
          ),
        ],
      ),
    );
  }
}

class _QuickAction extends StatelessWidget {
  const _QuickAction({required this.icon, required this.label, required this.onTap});
  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Material(
        color: AppColors.surfaceAlt,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
          side: const BorderSide(color: AppColors.border),
        ),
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

class _AtrasadaCard extends StatelessWidget {
  const _AtrasadaCard({required this.request, required this.onTap});
  final LoanRequest request;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.primaryDark,
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          child: Row(
            children: [
              Container(
                width: 40,
                height: 40,
                decoration: BoxDecoration(color: AppColors.dangerSoft, borderRadius: BorderRadius.circular(12)),
                child: const Icon(Icons.warning_amber_rounded, color: AppColors.danger, size: 20),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Pedido ${request.code} • ATRASADA', style: AppType.label.copyWith(color: Colors.white, fontSize: 13)),
                    Text('${request.summary} • toque para devolver',
                        maxLines: 1, overflow: TextOverflow.ellipsis,
                        style: AppType.caption.copyWith(color: Colors.white.withValues(alpha: 0.85))),
                  ],
                ),
              ),
              Container(
                width: 32,
                height: 32,
                decoration: const BoxDecoration(color: AppColors.primary, shape: BoxShape.circle),
                child: const Icon(Icons.chevron_right_rounded, color: Colors.white, size: 18),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _PendingGrid extends StatelessWidget {
  const _PendingGrid({required this.requests, required this.onTap});
  final List<LoanRequest> requests;
  final ValueChanged<LoanRequest> onTap;

  @override
  Widget build(BuildContext context) {
    final now = AppClock.now();
    return GridView.count(
      crossAxisCount: 2,
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      mainAxisSpacing: 12,
      crossAxisSpacing: 12,
      childAspectRatio: 0.98,
      children: [
        for (final r in requests)
          _PendingCard(request: r, atrasada: r.deliveryStatusAt(now) == DeliveryStatus.atrasada, onTap: () => onTap(r)),
      ],
    );
  }
}

class _PendingCard extends StatelessWidget {
  const _PendingCard({required this.request, required this.atrasada, required this.onTap});
  final LoanRequest request;
  final bool atrasada;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.border),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(10),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                height: 56,
                decoration: BoxDecoration(color: AppColors.primarySoft, borderRadius: BorderRadius.circular(12)),
                child: const Icon(Icons.inventory_2_outlined, color: AppColors.primary, size: 28),
              ),
              const SizedBox(height: 8),
              Text(request.summary, maxLines: 1, overflow: TextOverflow.ellipsis, style: AppType.label.copyWith(fontSize: 14, height: 20 / 14)),
              const SizedBox(height: 4),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(request.code, style: AppType.code.copyWith(fontSize: 12, color: AppColors.inkMuted)),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                    decoration: BoxDecoration(
                      color: atrasada ? AppColors.dangerSoft : AppColors.primarySoft,
                      borderRadius: BorderRadius.circular(9999),
                    ),
                    child: Text(
                      atrasada ? 'ATRASADA' : 'PENDENTE',
                      style: AppType.caption.copyWith(
                        fontSize: 11,
                        fontWeight: FontWeight.w600,
                        color: atrasada ? AppColors.danger : AppColors.primaryDark,
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
