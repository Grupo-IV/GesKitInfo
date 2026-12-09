import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/route_args.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/utils/app_clock.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_dropdown.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_text_field.dart';
import '../../../../data/models/problem_report.dart';
import '../../../../data/repositories/request_repository.dart';

/// S4 / S4t · Relatar problema num equipamento.
class RelatarProblemaScreen extends StatefulWidget {
  const RelatarProblemaScreen({super.key, required this.args});
  final ProblemArgs args;

  @override
  State<RelatarProblemaScreen> createState() => _RelatarProblemaScreenState();
}

class _RelatarProblemaScreenState extends State<RelatarProblemaScreen> {
  final _desc = TextEditingController();
  ProblemType? _type;
  bool _busy = false;
  String? _error;

  @override
  void dispose() {
    _desc.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (_type == null) {
      setState(() => _error = 'Seleccione o tipo de problema.');
      return;
    }
    if (_desc.text.trim().isEmpty) {
      setState(() => _error = 'Descreva o problema detectado.');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    final report = ProblemReport(
      equipmentCode: widget.args.code,
      type: _type!,
      description: _desc.text.trim(),
      reportedAt: AppClock.now(),
    );
    final id = widget.args.requestId;
    if (id != null) {
      await sl.get<RequestRepository>().reportProblem(id, report);
    }
    if (!mounted) return;
    setState(() => _busy = false);
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Problema relatado e registado no pedido.')),
    );
    Navigator.of(context).maybePop();
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: GkHeader(title: 'Relatar problema', subtitle: widget.args.code),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GkDropdown<ProblemType>(
            label: 'Tipo de problema',
            hint: 'Seleccione o tipo',
            icon: Icons.report_gmailerrorred_outlined,
            items: ProblemType.values,
            value: _type,
            itemLabel: (t) => t.label,
            onChanged: (t) => setState(() => _type = t),
          ),
          const SizedBox(height: 14),
          GkTextField(
            label: 'Descrição',
            hint: 'Descreva o problema detectado no equipamento',
            controller: _desc,
            maxLines: 4,
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            Text(_error!, style: AppType.caption.copyWith(color: AppColors.danger, fontWeight: FontWeight.w600)),
          ],
          const SizedBox(height: 16),
          GkButton(label: _busy ? 'A enviar…' : 'Registar problema', onPressed: _busy ? null : _submit),
        ],
      ),
    );
  }
}
