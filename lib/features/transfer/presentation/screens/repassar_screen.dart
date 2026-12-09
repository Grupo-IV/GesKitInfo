import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/utils/date_format_pt.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_dropdown.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_info_row.dart';
import '../../../../core/widgets/gk_loading.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/mock/mock_seed.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/user.dart';
import '../../../../data/repositories/request_repository.dart';

/// S9 · Repassar pedido (F5): escolher modo de entrega e destinatário.
class RepassarScreen extends StatefulWidget {
  const RepassarScreen({super.key, required this.args});
  final RequestArgs args;

  @override
  State<RepassarScreen> createState() => _RepassarScreenState();
}

class _RepassarScreenState extends State<RepassarScreen> {
  late Future<LoanRequest> _future;
  TransferNavMode _mode = TransferNavMode.online;
  User? _dest;

  @override
  void initState() {
    super.initState();
    _future = sl.get<RequestRepository>().byId(widget.args.requestId).then((r) => r.valueOrNull!);
  }

  void _generate(LoanRequest r) {
    if (_dest == null) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Escolha o destinatário.')));
      return;
    }
    if (_mode == TransferNavMode.offline) {
      Navigator.of(context).pushReplacementNamed(
        AppRoutes.wifiDirect,
        arguments: TransferArgs(r.id, mode: TransferNavMode.offline, toUser: _dest!.name),
      );
    } else {
      Navigator.of(context).pushReplacementNamed(
        AppRoutes.codigoRepasse,
        arguments: TransferArgs(r.id, mode: TransferNavMode.online, toUser: _dest!.name),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Repassar pedido', subtitle: 'Escolha o modo de entrega (F5)'),
      body: FutureBuilder<LoanRequest>(
        future: _future,
        builder: (context, snap) {
          if (!snap.hasData) return const GkLoading();
          final r = snap.data!;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text('Modo de entrega', style: AppType.label),
              const SizedBox(height: 8),
              _ModeTile(
                title: 'Online (servidor central)',
                subtitle: 'Gera o código via Internet. O servidor regista e valida a transferência.',
                icon: Icons.cloud_outlined,
                selected: _mode == TransferNavMode.online,
                onTap: () => setState(() => _mode = TransferNavMode.online),
              ),
              const SizedBox(height: 10),
              _ModeTile(
                title: 'Offline (Wi-Fi Direct)',
                subtitle: 'Ligação directa entre dispositivos, sem servidor. Sincroniza quando houver rede.',
                icon: Icons.wifi_tethering_rounded,
                selected: _mode == TransferNavMode.offline,
                onTap: () => setState(() => _mode = TransferNavMode.offline),
              ),
              const SizedBox(height: 16),
              GkDropdown<User>(
                label: 'Destinatário',
                hint: 'Escolha o colega',
                icon: Icons.person_outline_rounded,
                items: MockSeed.colegas(),
                value: _dest,
                itemLabel: (u) => '${u.name} • ${u.department}',
                onChanged: (u) => setState(() => _dest = u),
              ),
              const SizedBox(height: 16),
              GkCard(
                child: Column(
                  children: [
                    GkInfoRow(label: 'Pedido', value: r.code),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Equipamentos', value: '${r.equipmentCodes.length}'),
                    const Divider(height: 18),
                    GkInfoRow(label: 'Prazo mantém-se', value: DatePt.dateTime(r.dueAt)),
                  ],
                ),
              ),
              const SizedBox(height: 14),
              const GkBanner(
                tone: GkBannerTone.info,
                message: 'O código fica associado à data/hora e ao local actual. Ambos podem cancelar antes da confirmação.',
              ),
              const SizedBox(height: 16),
              GkButton(label: 'Gerar código de repasse', onPressed: () => _generate(r)),
              const SizedBox(height: 10),
              GkButton(label: 'Cancelar', variant: GkButtonVariant.text, onPressed: () => Navigator.of(context).maybePop()),
            ],
          );
        },
      ),
    );
  }
}

class _ModeTile extends StatelessWidget {
  const _ModeTile({required this.title, required this.subtitle, required this.icon, required this.selected, required this.onTap});
  final String title;
  final String subtitle;
  final IconData icon;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: selected ? AppColors.primarySoft : AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: selected ? AppColors.primary : AppColors.border, width: selected ? 1.5 : 1),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Row(
            children: [
              Icon(icon, color: AppColors.primary, size: 22),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(title, style: AppType.label.copyWith(fontSize: 14)),
                    const SizedBox(height: 2),
                    Text(subtitle, style: AppType.caption),
                  ],
                ),
              ),
              Icon(selected ? Icons.radio_button_checked_rounded : Icons.radio_button_unchecked_rounded, color: selected ? AppColors.primary : AppColors.inkMuted, size: 20),
            ],
          ),
        ),
      ),
    );
  }
}
