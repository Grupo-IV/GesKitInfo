import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/location_zone.dart';
import '../../../../data/repositories/location_repository.dart';

/// L2 · Detalhe de local (F8).
class DetalheLocalScreen extends StatelessWidget {
  const DetalheLocalScreen({super.key, required this.args});
  final LocationArgs args;

  @override
  Widget build(BuildContext context) {
    final repo = sl.get<LocationRepository>();
    return GkScreenScaffold(
      header: const GkHeader(title: 'Detalhe do local', subtitle: 'F8'),
      body: FutureBuilder(
        future: repo.byId(args.locationId),
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final zone = snap.data!.valueOrNull;
          if (zone == null) return Text('Local não encontrado.', style: AppType.caption);
          final isGps = zone.kind == LocationKind.gps;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Container(
                height: 120,
                decoration: BoxDecoration(
                  color: AppColors.primarySoft,
                  borderRadius: BorderRadius.circular(16),
                ),
                child: Center(
                  child: Icon(isGps ? Icons.map_outlined : Icons.wifi_tethering_rounded, size: 48, color: AppColors.primary),
                ),
              ),
              const SizedBox(height: 16),
              Text(zone.name, style: AppType.h2),
              const SizedBox(height: 12),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Tipo', value: isGps ? 'GPS (lat/lon/raio)' : 'Wi-Fi/BLE (SSIDs)'),
                    const Divider(height: 18),
                    if (isGps) ...[
                      GkInfoRow(label: 'Latitude', value: zone.latitude!.toStringAsFixed(7)),
                      const Divider(height: 18),
                      GkInfoRow(label: 'Longitude', value: zone.longitude!.toStringAsFixed(7)),
                      const Divider(height: 18),
                      GkInfoRow(label: 'Raio', value: '${zone.radiusMeters} m'),
                    ] else ...[
                      for (var i = 0; i < zone.wifiIds.length; i++) ...[
                        if (i > 0) const Divider(height: 18),
                        GkInfoRow(label: 'ID ${i + 1}', value: zone.wifiIds[i]),
                      ],
                    ],
                    const Divider(height: 18),
                    GkInfoRow(label: 'Registado por', value: zone.createdBy),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              const GkBanner(
                tone: GkBannerTone.info,
                message: 'Os locais servem para detectar a presença no campus (lembretes F4) e validar levantamento/devolução no DTI.',
              ),
              const SizedBox(height: 16),
              GkButton(
                label: 'Eliminar local',
                icon: Icons.delete_outline_rounded,
                variant: GkButtonVariant.danger,
                onPressed: () async {
                  final ok = await showDialog<bool>(
                    context: context,
                    builder: (ctx) => AlertDialog(
                      title: const Text('Eliminar local?'),
                      content: Text('Eliminar "${zone.name}" da lista global de locais?'),
                      actions: [
                        TextButton(onPressed: () => Navigator.of(ctx).pop(false), child: const Text('Cancelar')),
                        TextButton(onPressed: () => Navigator.of(ctx).pop(true), child: const Text('Eliminar')),
                      ],
                    ),
                  );
                  if (ok == true && context.mounted) {
                    await repo.remove(zone.id);
                    if (context.mounted) Navigator.of(context).maybePop();
                  }
                },
              ),
            ],
          );
        },
      ),
    );
  }
}
