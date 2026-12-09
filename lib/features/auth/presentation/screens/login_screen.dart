import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_logo.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_text_field.dart';
import '../../../../data/models/user_role.dart';
import '../../../../data/repositories/auth_repository.dart';
import '../../auth_flow.dart';

/// A1 · Login (F2).
class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _email = TextEditingController();
  final _pass = TextEditingController();
  final _auth = sl.get<AuthRepository>();
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _email.dispose();
    _pass.dispose();
    super.dispose();
  }

  Future<void> _run(Future<void> Function() action) async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await action();
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _login() => _run(() async {
        final res = await _auth.login(_email.text, _pass.text);
        if (!mounted) return;
        res.when(
          ok: (session) => enterSession(context, session),
          err: (msg) => setState(() => _error = msg),
        );
      });

  Future<void> _demo(UserRole role) => _run(() async {
        final res = await _auth.loginAsDemo(role);
        if (!mounted) return;
        res.when(
          ok: (session) => enterSession(context, session),
          err: (msg) => setState(() => _error = msg),
        );
      });

  void _showDemoSheet() {
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: Colors.white,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => SafeArea(
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('Entrar como…', style: AppType.h2),
              const SizedBox(height: 4),
              Text('Contas de demonstração (palavra-passe 1234).', style: AppType.caption),
              const SizedBox(height: 16),
              GkButton(
                label: 'Solicitante — Ana Ramos',
                icon: Icons.person_outline_rounded,
                onPressed: () {
                  Navigator.of(ctx).pop();
                  _demo(UserRole.solicitante);
                },
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Técnico DTI — Manuel Lopes',
                icon: Icons.engineering_outlined,
                variant: GkButtonVariant.neutral,
                onPressed: () {
                  Navigator.of(ctx).pop();
                  _demo(UserRole.tecnico);
                },
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: Padding(
        padding: const EdgeInsets.fromLTRB(16, 40, 16, 30),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const GkLogo(size: 52),
            const SizedBox(height: 14),
            Text('GesKitInfo', style: AppType.h1.copyWith(color: Colors.white, fontSize: 28, height: 34 / 28, letterSpacing: -0.4)),
            const SizedBox(height: 4),
            Text(
              'Gestão de Empréstimo de Equipamentos • DTI/ISPTEC',
              style: AppType.body14.copyWith(color: Colors.white.withValues(alpha: 0.9)),
            ),
          ],
        ),
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text('Iniciar sessão', style: AppType.h1),
          const SizedBox(height: 16),
          GkTextField(
            label: 'Email institucional',
            hint: 'nome@isptec.co.ao',
            controller: _email,
            icon: Icons.mail_outline_rounded,
            keyboardType: TextInputType.emailAddress,
          ),
          const SizedBox(height: 14),
          GkTextField(
            label: 'Palavra-passe',
            hint: 'A sua palavra-passe',
            controller: _pass,
            icon: Icons.lock_outline_rounded,
            obscure: true,
          ),
          if (_error != null) ...[
            const SizedBox(height: 12),
            _ErrorBox(_error!),
          ],
          const SizedBox(height: 16),
          _loading
              ? const Padding(
                  padding: EdgeInsets.symmetric(vertical: 8),
                  child: Center(child: CircularProgressIndicator(color: AppColors.primary)),
                )
              : GkButton(label: 'Entrar', onPressed: _login),
          const SizedBox(height: 14),
          Row(
            children: [
              const Expanded(child: Divider()),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 12),
                child: Text('ou', style: AppType.caption),
              ),
              const Expanded(child: Divider()),
            ],
          ),
          const SizedBox(height: 14),
          GkButton(
            label: 'Entrar com Google',
            icon: Icons.g_mobiledata_rounded,
            variant: GkButtonVariant.neutral,
            onPressed: _loading ? null : () => Navigator.of(context).pushNamed(AppRoutes.google),
          ),
          const SizedBox(height: 8),
          Center(
            child: TextButton(
              onPressed: _loading ? null : _showDemoSheet,
              child: Text('Entrar como…', style: AppType.caption.copyWith(color: AppColors.primary, fontWeight: FontWeight.w600)),
            ),
          ),
          const Divider(),
          const SizedBox(height: 8),
          Center(
            child: Column(
              children: [
                Text('Ainda não tem conta institucional?', style: AppType.caption),
                TextButton(
                  onPressed: _loading ? null : () => Navigator.of(context).pushNamed(AppRoutes.registo),
                  child: Text('Criar conta', style: AppType.label.copyWith(color: AppColors.primary)),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _ErrorBox extends StatelessWidget {
  const _ErrorBox(this.message);
  final String message;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: AppColors.dangerSoft,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Row(
        children: [
          const Icon(Icons.error_outline_rounded, color: AppColors.danger, size: 18),
          const SizedBox(width: 8),
          Expanded(
            child: Text(message, style: AppType.caption.copyWith(color: AppColors.danger, fontWeight: FontWeight.w600)),
          ),
        ],
      ),
    );
  }
}
