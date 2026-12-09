import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_empty_state.dart';
import '../../../../core/widgets/gk_equipment_tile.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/repositories/equipment_repository.dart';
import '../../../../data/repositories/request_repository.dart';
import '../../../../state/app_scope.dart';
import '../../controller/compor_pedido_controller.dart';

/// T2 / T2b · Compor pedido (F3).
class ComporPedidoScreen extends StatefulWidget {
  const ComporPedidoScreen({super.key});

  @override
  State<ComporPedidoScreen> createState() => _ComporPedidoScreenState();
}

class _ComporPedidoScreenState extends State<ComporPedidoScreen> {
  late final ComporPedidoController _c = ComporPedidoController(sl.get<EquipmentRepository>());
  final _requests = sl.get<RequestRepository>();
  bool _busy = false;

  @override
  void dispose() {
    _c.dispose();
    super.dispose();
  }

  Future<void> _scan() async {
    final code = await Navigator.of(context).pushNamed(
      AppRoutes.scan,
      arguments: const ScanArgs(mode: ScanMode.equipamento),
    );
    if (code is String) {
      await _c.addByCode(code);
      if (_c.lastError != null && mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(_c.lastError!)));
      }
    }
  }

  Future<void> _register({required bool ownName}) async {
    if (_c.isEmpty) return;
    setState(() => _busy = true);
    final state = AppScope.read(context);
    final req = await _requests.registerNew(
      requesterName: ownName ? state.displayName : 'Ana Ramos',
      requesterDepartment: ownName ? state.department : 'DET — Engenharia Informática',
      technicianName: state.displayName,
      equipmentCodes: _c.codes,
      summary: _c.summary,
      ownName: ownName,
    );
    if (!mounted) return;
    if (ownName) {
      await _requests.confirmPickup(req.id);
      if (!mounted) return;
      Navigator.of(context).pushReplacementNamed(
        AppRoutes.comprovativo,
        arguments: ComprovativoArgs(req.id, emNomeProprio: true),
      );
    } else {
      Navigator.of(context).pushReplacementNamed(
        AppRoutes.pedidoRegistado,
        arguments: RequestArgs(req.id),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Compor pedido', subtitle: 'Registo de levantamento (F3)'),
      scrollable: false,
      body: ListenableBuilder(
        listenable: _c,
        builder: (context, _) {
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              GkBanner(
                tone: GkBannerTone.info,
                message: 'Leia o código de cada equipamento pedido pelo solicitante. Pode adicionar, remover ou ver detalhes.',
              ),
              const SizedBox(height: 14),
              GkButton(
                label: '+ Ler equipamento',
                icon: Icons.qr_code_scanner_rounded,
                variant: GkButtonVariant.accent,
                onPressed: _busy ? null : _scan,
              ),
              const SizedBox(height: 16),
              Text('Equipamentos (${_c.items.length})', style: AppType.h2.copyWith(fontSize: 16)),
              const SizedBox(height: 10),
              Expanded(
                child: _c.isEmpty
                    ? const GkEmptyState(
                        title: 'Sem equipamentos',
                        message: 'Leia o primeiro código para começar a compor o pedido.',
                        icon: Icons.inventory_2_outlined,
                      )
                    : ListView.separated(
                        itemCount: _c.items.length,
                        separatorBuilder: (_, _) => const SizedBox(height: 10),
                        itemBuilder: (context, i) {
                          final eq = _c.items[i];
                          return GkEquipmentTile(
                            name: eq.name,
                            code: eq.code,
                            subtitle: eq.category,
                            icon: eq.icon,
                            trailing: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                IconButton(
                                  icon: const Icon(Icons.info_outline_rounded, color: AppColors.inkMuted),
                                  tooltip: 'Detalhes',
                                  onPressed: () => Navigator.of(context).pushNamed(
                                    AppRoutes.detalheEquipamento,
                                    arguments: EquipmentArgs(eq.code, consulta: true),
                                  ),
                                ),
                                IconButton(
                                  icon: const Icon(Icons.delete_outline_rounded, color: AppColors.danger),
                                  tooltip: 'Remover',
                                  onPressed: () => _c.remove(eq.code),
                                ),
                              ],
                            ),
                          );
                        },
                      ),
              ),
              const SizedBox(height: 8),
              GkButton(
                label: _busy ? 'A registar…' : 'Registar levantamento',
                onPressed: (_busy || _c.isEmpty) ? null : () => _register(ownName: false),
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Levantar em nome próprio',
                variant: GkButtonVariant.neutral,
                onPressed: (_busy || _c.isEmpty) ? null : () => _register(ownName: true),
              ),
            ],
          );
        },
      ),
    );
  }
}
