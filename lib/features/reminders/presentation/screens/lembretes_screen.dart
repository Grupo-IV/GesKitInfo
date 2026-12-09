import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_empty_state.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/reminder.dart';
import '../../../../data/repositories/reminder_repository.dart';
import '../../../../services/location_service.dart';
import '../../../../state/app_scope.dart';
import '../../../../state/app_state.dart';

/// X1 / X1t · Lembretes de devolução (F4).
class LembretesScreen extends StatefulWidget {
  const LembretesScreen({super.key, this.inShell = false});
  final bool inShell;

  @override
  State<LembretesScreen> createState() => _LembretesScreenState();
}

class _LembretesScreenState extends State<LembretesScreen> {
  late Future<List<Reminder>> _future;

  @override
  void initState() {
    super.initState();
    _future = sl.get<ReminderRepository>().all();
  }

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final isTecnico = state.profile == AppProfile.tecnico;
    final location = sl.get<LocationService>();

    return GkScreenScaffold(
      reserveBottomSpace: widget.inShell,
      scrollable: false,
      header: GkHeader(
        title: 'Lembretes',
        subtitle: isTecnico ? 'DTI — avisos (F4)' : 'Devolução (F4)',
        showBack: !widget.inShell,
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GkBanner(
            tone: location.isInsideIsptec ? GkBannerTone.info : GkBannerTone.warning,
            title: 'Local detectado: ${location.currentLabel()}',
            message: location.isInsideIsptec
                ? 'Está num local do ISPTEC. Os lembretes de devolução ficam activos.'
                : 'Fora do ISPTEC. Só pedidos ATRASADA geram lembretes (notificação + email).',
          ),
          const SizedBox(height: 16),
          Expanded(
            child: FutureBuilder<List<Reminder>>(
              future: _future,
              builder: (context, snap) {
                if (!snap.hasData) return const GkLoading();
                final list = snap.data!;
                if (list.isEmpty) {
                  return const GkEmptyState(title: 'Sem lembretes', message: 'Não há devoluções a recordar.', icon: Icons.notifications_none_rounded);
                }
                return ListView.separated(
                  itemCount: list.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 10),
                  itemBuilder: (context, i) => _ReminderCard(
                    reminder: list[i],
                    onTap: () => Navigator.of(context).pushNamed(AppRoutes.detalhePedido, arguments: RequestArgs(list[i].requestId)),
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

class _ReminderCard extends StatelessWidget {
  const _ReminderCard({required this.reminder, required this.onTap});
  final Reminder reminder;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final atrasada = reminder.level == ReminderLevel.atrasada;
    final fg = atrasada ? AppColors.danger : AppColors.primaryDark;
    final bg = atrasada ? AppColors.dangerSoft : AppColors.primarySoft;
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16), side: const BorderSide(color: AppColors.border)),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 40,
                height: 40,
                decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(12)),
                child: Icon(atrasada ? Icons.warning_amber_rounded : Icons.notifications_active_outlined, color: fg, size: 20),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Expanded(child: Text(reminder.title, style: AppType.label.copyWith(fontSize: 14))),
                        if (reminder.viaEmail)
                          const Icon(Icons.mail_outline_rounded, size: 16, color: AppColors.inkMuted),
                      ],
                    ),
                    const SizedBox(height: 4),
                    Text(reminder.message, style: AppType.caption),
                    const SizedBox(height: 6),
                    Text(DatePt.dateTime(reminder.createdAt), style: AppType.caption.copyWith(color: AppColors.inkMuted)),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
