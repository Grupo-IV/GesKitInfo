import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../services/p2p_service.dart';

/// S12 · Rede Wi-Fi Direct (offline): descoberta de dispositivos próximos.
class WifiDirectScreen extends StatefulWidget {
  const WifiDirectScreen({super.key, required this.args});
  final TransferArgs args;

  @override
  State<WifiDirectScreen> createState() => _WifiDirectScreenState();
}

class _WifiDirectScreenState extends State<WifiDirectScreen> {
  late Future<List<P2pPeer>> _future;

  @override
  void initState() {
    super.initState();
    _future = sl.get<P2pService>().discoverPeers();
  }

  void _connect(P2pPeer peer) {
    Navigator.of(context).pushReplacementNamed(
      AppRoutes.codigoRepasse,
      arguments: TransferArgs(widget.args.requestId, mode: TransferNavMode.offline, toUser: peer.name),
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Rede Wi-Fi Direct', subtitle: 'Repasse offline • sem servidor'),
      body: FutureBuilder<List<P2pPeer>>(
        future: _future,
        builder: (context, snap) {
          final loading = !snap.hasData;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  if (loading)
                    const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(strokeWidth: 2, color: AppColors.primary))
                  else
                    const Icon(Icons.check_circle_rounded, color: AppColors.success, size: 18),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      loading ? 'A procurar dispositivos próximos…' : 'Seleccione o colega destinatário para ligar',
                      style: AppType.caption,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              Text('Dispositivos disponíveis', style: AppType.label),
              const SizedBox(height: 10),
              if (loading)
                const Padding(padding: EdgeInsets.only(top: 24), child: Center(child: CircularProgressIndicator(color: AppColors.primary)))
              else
                for (final peer in snap.data!)
                  Padding(
                    padding: const EdgeInsets.only(bottom: 10),
                    child: Material(
                      color: AppColors.surfaceAlt,
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16), side: const BorderSide(color: AppColors.border)),
                      clipBehavior: Clip.antiAlias,
                      child: InkWell(
                        onTap: () => _connect(peer),
                        child: Padding(
                          padding: const EdgeInsets.all(14),
                          child: Row(
                            children: [
                              Container(
                                width: 44,
                                height: 44,
                                decoration: BoxDecoration(color: AppColors.primarySoft, borderRadius: BorderRadius.circular(12)),
                                child: const Icon(Icons.smartphone_rounded, color: AppColors.primary, size: 22),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(peer.name, style: AppType.label.copyWith(fontSize: 14)),
                                    const SizedBox(height: 2),
                                    Text(peer.device, style: AppType.caption),
                                  ],
                                ),
                              ),
                              const Icon(Icons.link_rounded, color: AppColors.primary),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
              const SizedBox(height: 8),
              GkButton(
                label: 'Wi-Fi Direct indisponível? Usar modo online',
                variant: GkButtonVariant.neutral,
                onPressed: () => Navigator.of(context).pushReplacementNamed(
                  AppRoutes.codigoRepasse,
                  arguments: TransferArgs(widget.args.requestId, mode: TransferNavMode.online, toUser: widget.args.toUser),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
