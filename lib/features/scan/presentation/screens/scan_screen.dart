import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_text_field.dart';
import '../../../../core/widgets/scan_frame.dart';
import '../../../../data/repositories/equipment_repository.dart';
import '../../../../data/repositories/request_repository.dart';

/// C1a/C1a-rep/C1b/C1c · Leitura de código (QR/numérico) simulada.
class ScanScreen extends StatefulWidget {
  const ScanScreen({super.key, required this.args});

  final ScanArgs args;

  @override
  State<ScanScreen> createState() => _ScanScreenState();
}

class _ScanScreenState extends State<ScanScreen> {
  final _code = TextEditingController();
  bool _busy = false;
  String? _error;

  ScanMode get _mode => widget.args.mode;

  ({String title, String subtitle, String hint, String demo, bool equipment}) get _cfg {
    return switch (_mode) {
      ScanMode.levantar => (title: 'Ler código do pedido', subtitle: 'Levantamento (C1a)', hint: 'Ex.: 0123', demo: '0123', equipment: false),
      ScanMode.repasse => (title: 'Ler código de repasse', subtitle: 'Receber repasse (C1a-rep)', hint: 'Ex.: 0123', demo: '0123', equipment: false),
      ScanMode.receber => (title: 'Receber equipamento', subtitle: 'Recepção (C1b)', hint: 'Ex.: 0123', demo: '0123', equipment: false),
      ScanMode.equipamento => (title: 'Ler equipamento', subtitle: 'Compor pedido (C1c)', hint: 'Ex.: EQ-0412', demo: 'EQ-0412', equipment: true),
    };
  }

  @override
  void dispose() {
    _code.dispose();
    super.dispose();
  }

  Future<void> _submit(String raw) async {
    final code = raw.trim();
    if (code.isEmpty) {
      setState(() => _error = 'Introduza ou leia um código.');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });

    if (_cfg.equipment) {
      final res = await sl.get<EquipmentRepository>().byCode(code);
      if (!mounted) return;
      setState(() => _busy = false);
      res.when(
        ok: (eq) => Navigator.of(context).pop(eq.code),
        err: (msg) => setState(() => _error = msg),
      );
      return;
    }

    final res = await sl.get<RequestRepository>().byId(code);
    if (!mounted) return;
    setState(() => _busy = false);
    res.when(
      ok: (req) {
        final route = switch (_mode) {
          ScanMode.levantar => AppRoutes.confirmarLevantamento,
          ScanMode.repasse => AppRoutes.confirmarRepasse,
          ScanMode.receber => AppRoutes.conferirDevolucao,
          ScanMode.equipamento => AppRoutes.confirmarLevantamento,
        };
        Navigator.of(context).pushReplacementNamed(route, arguments: RequestArgs(req.id));
      },
      err: (msg) => setState(() => _error = msg),
    );
  }

  @override
  Widget build(BuildContext context) {
    final cfg = _cfg;
    return GkScreenScaffold(
      header: GkHeader(title: cfg.title, subtitle: cfg.subtitle),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Center(child: ScanFrame(size: MediaQuery.of(context).size.width * 0.62)),
          const SizedBox(height: 16),
          Text(
            'Aponte a câmara ao QR do código. Nesta etapa, a leitura é simulada.',
            textAlign: TextAlign.center,
            style: AppType.caption,
          ),
          const SizedBox(height: 16),
          _busy
              ? const Padding(padding: EdgeInsets.all(8), child: Center(child: CircularProgressIndicator(color: AppColors.primary)))
              : GkButton(
                  label: 'Simular leitura',
                  icon: Icons.qr_code_2_rounded,
                  variant: GkButtonVariant.accent,
                  onPressed: () => _submit(cfg.demo),
                ),
          const SizedBox(height: 20),
          Row(
            children: [
              const Expanded(child: Divider()),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 12),
                child: Text('ou introduza manualmente', style: AppType.caption),
              ),
              const Expanded(child: Divider()),
            ],
          ),
          const SizedBox(height: 16),
          GkTextField(
            label: cfg.equipment ? 'Código do equipamento' : 'Número do pedido',
            hint: cfg.hint,
            controller: _code,
            icon: Icons.tag_rounded,
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            GkBanner(message: _error!, tone: GkBannerTone.danger),
          ],
          const SizedBox(height: 16),
          GkButton(label: 'Confirmar código', onPressed: _busy ? null : () => _submit(_code.text)),
        ],
      ),
    );
  }
}
