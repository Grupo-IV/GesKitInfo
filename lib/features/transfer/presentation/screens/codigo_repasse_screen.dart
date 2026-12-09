import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_code_badge.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/transfer.dart';
import '../../../../data/models/transfer_mode.dart';
import '../../../../data/repositories/transfer_repository.dart';
import '../../../../services/location_service.dart';

/// S10 · Código de repasse (online/offline).
class CodigoRepasseScreen extends StatefulWidget {
  const CodigoRepasseScreen({super.key, required this.args});
  final TransferArgs args;

  @override
  State<CodigoRepasseScreen> createState() => _CodigoRepasseScreenState();
}

class _CodigoRepasseScreenState extends State<CodigoRepasseScreen> {
  final _transfers = sl.get<TransferRepository>();
  late Future<Transfer> _future;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _future = _create();
  }

  Future<Transfer> _create() async {
    final mode = widget.args.mode == TransferNavMode.offline ? TransferMode.offline : TransferMode.online;
    final res = await _transfers.createTransfer(
      requestId: widget.args.requestId,
      toUser: widget.args.toUser ?? 'Colega',
      mode: mode,
      location: sl.get<LocationService>().currentLabel(),
    );
    return res.valueOrNull!;
  }

  Future<void> _simulateConfirm(Transfer t) async {
    setState(() => _busy = true);
    final res = await _transfers.confirmTransfer(t.code);
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (_) => Navigator.of(context).pushReplacementNamed(AppRoutes.repasseConcluido, arguments: RequestArgs(t.requestId)),
      err: (_) {},
    );
  }

  @override
  Widget build(BuildContext context) {
    final offline = widget.args.mode == TransferNavMode.offline;
    return GkScreenScaffold(
      header: GkHeader(title: 'Código de repasse', subtitle: offline ? 'Offline • Wi-Fi Direct' : 'Online • servidor central'),
      body: FutureBuilder<Transfer>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final t = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkCodeBadge(code: t.code, label: offline ? 'Offline' : 'Online'),
              const SizedBox(height: 16),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Destinatário', value: t.toUser),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Data / hora', value: DatePt.dateTime(t.createdAt)),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Local', value: t.location),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Modo', value: t.mode.label),
                  ],
                ),
              ),
              const SizedBox(height: 14),
              const GkBanner(
                tone: GkBannerTone.info,
                title: 'Aguardando destinatário…',
                message: 'O destinatário lê este código em "Receber repasse". Confirmação automática quando aceitar.',
              ),
              const SizedBox(height: 16),
              GkButton(
                label: _busy ? 'A confirmar…' : 'Simular: destinatário confirmou',
                onPressed: _busy ? null : () => _simulateConfirm(t),
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Cancelar repasse',
                variant: GkButtonVariant.danger,
                onPressed: _busy ? null : () => Navigator.of(context).maybePop(),
              ),
            ],
          );
        },
      ),
    );
  }
}
