import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_empty_state.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/location_zone.dart';
import '../../../../data/repositories/location_repository.dart';

/// L1 · Lista de locais (F8).
class ListaLocaisScreen extends StatefulWidget {
  const ListaLocaisScreen({super.key, this.inShell = false});
  final bool inShell;

  @override
  State<ListaLocaisScreen> createState() => _ListaLocaisScreenState();
}

class _ListaLocaisScreenState extends State<ListaLocaisScreen> {
  final _locations = sl.get<LocationRepository>();
  late Future<List<LocationZone>> _future;

  @override
  void initState() {
    super.initState();
    _future = _locations.all();
  }

  void _reload() => setState(() => _future = _locations.all());

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      reserveBottomSpace: widget.inShell,
      scrollable: false,
      header: GkHeader(title: 'Locais', subtitle: 'Registados pelo DTI (F8)', showBack: !widget.inShell),
      footer: GkButton(
        label: 'Registar local',
        icon: Icons.add_location_alt_outlined,
        onPressed: () => Navigator.of(context).pushNamed(AppRoutes.registarLocal).then((_) => _reload()),
      ),
      body: FutureBuilder<List<LocationZone>>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final list = snap.data!;
          if (list.isEmpty) {
            return const GkEmptyState(title: 'Sem locais', message: 'Registe o primeiro local do campus.', icon: Icons.place_outlined);
          }
          return ListView.separated(
            itemCount: list.length,
            separatorBuilder: (_, _) => const SizedBox(height: 10),
            itemBuilder: (context, i) => _LocalCard(
              zone: list[i],
              onTap: () => Navigator.of(context)
                  .pushNamed(AppRoutes.detalheLocal, arguments: LocationArgs(list[i].id))
                  .then((_) => _reload()),
            ),
          );
        },
      ),
    );
  }
}

class _LocalCard extends StatelessWidget {
  const _LocalCard({required this.zone, required this.onTap});
  final LocationZone zone;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final isGps = zone.kind == LocationKind.gps;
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
                child: Icon(isGps ? Icons.gps_fixed_rounded : Icons.wifi_tethering_rounded, color: AppColors.primary, size: 22),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Flexible(child: Text(zone.name, maxLines: 1, overflow: TextOverflow.ellipsis, style: AppType.label.copyWith(fontSize: 14))),
                        if (zone.isDti) ...[
                          const SizedBox(width: 6),
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                            decoration: BoxDecoration(color: AppColors.accent, borderRadius: BorderRadius.circular(9999)),
                            child: Text('DTI', style: AppType.caption.copyWith(fontSize: 10, fontWeight: FontWeight.w700, color: AppColors.ink)),
                          ),
                        ],
                      ],
                    ),
                    const SizedBox(height: 2),
                    Text(isGps ? 'GPS • raio ${zone.radiusMeters} m' : 'Wi-Fi/BLE • ${zone.wifiIds.length} IDs', style: AppType.caption),
                  ],
                ),
              ),
              const Icon(Icons.chevron_right_rounded, color: AppColors.inkMuted),
            ],
          ),
        ),
      ),
    );
  }
}
