import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_dropdown.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_text_field.dart';
import '../../../../core/utils/validators.dart';
import '../../../../data/models/department.dart';
import '../../../../data/repositories/auth_repository.dart';
import '../../auth_flow.dart';

/// A2 · Registo (F1).
class RegistoScreen extends StatefulWidget {
  const RegistoScreen({super.key});

  @override
  State<RegistoScreen> createState() => _RegistoScreenState();
}

class _RegistoScreenState extends State<RegistoScreen> {
  final _email = TextEditingController();
  final _pass = TextEditingController();
  final _conf = TextEditingController();
  final _auth = sl.get<AuthRepository>();

  Department? _dept;
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _email.dispose();
    _pass.dispose();
    _conf.dispose();
    super.dispose();
  }

  String? _validate() {
    if (!Validators.isEmail(_email.text)) return 'Introduza um email institucional válido.';
    if (_dept == null) return 'Seleccione o departamento.';
    if (!Validators.isStrongPassword(_pass.text)) {
      return 'A palavra-passe deve ter pelo menos 8 caracteres, com letras e números.';
    }
    if (_pass.text != _conf.text) return 'As palavras-passe não coincidem.';
    return null;
  }

  Future<void> _submit() async {
    final err = _validate();
    if (err != null) {
      setState(() => _error = err);
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    final res = await _auth.register(
      email: _email.text.trim(),
      department: _dept!.name,
      password: _pass.text,
    );
    if (!mounted) return;
    setState(() => _loading = false);
    res.when(
      ok: (session) => enterSession(context, session),
      err: (msg) => setState(() => _error = msg),
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Criar conta', subtitle: 'Registo de utilizador ISPTEC (F1)'),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GkTextField(
            label: 'Email institucional',
            hint: 'nome@isptec.co.ao',
            controller: _email,
            icon: Icons.mail_outline_rounded,
            keyboardType: TextInputType.emailAddress,
          ),
          const SizedBox(height: 14),
          GkDropdown<Department>(
            label: 'Área / Departamento',
            hint: 'Seleccione o departamento',
            icon: Icons.apartment_outlined,
            items: Departments.all,
            value: _dept,
            itemLabel: (d) => d.name,
            onChanged: (d) => setState(() => _dept = d),
          ),
          const SizedBox(height: 14),
          GkTextField(
            label: 'Palavra-passe',
            hint: 'Mínimo 8 caracteres, letras e números',
            controller: _pass,
            icon: Icons.lock_outline_rounded,
            obscure: true,
          ),
          const SizedBox(height: 14),
          GkTextField(
            label: 'Confirmar palavra-passe',
            hint: 'Repetir palavra-passe',
            controller: _conf,
            icon: Icons.lock_outline_rounded,
            obscure: true,
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            GkBanner(message: _error!, tone: GkBannerTone.danger),
          ],
          const SizedBox(height: 14),
          const GkBanner(
            tone: GkBannerTone.info,
            message:
                'O perfil (Solicitante ou Técnico DTI) é atribuído pelo servidor central. O email tem de ser único.',
          ),
          const SizedBox(height: 16),
          _loading
              ? const Center(child: CircularProgressIndicator(color: AppColors.primary))
              : GkButton(label: 'Registar', onPressed: _submit),
          const SizedBox(height: 10),
          GkButton(
            label: 'Registar com Google',
            icon: Icons.g_mobiledata_rounded,
            variant: GkButtonVariant.neutral,
            onPressed: _loading ? null : () => Navigator.of(context).pushNamed(AppRoutes.google),
          ),
        ],
      ),
    );
  }
}
