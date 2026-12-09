import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_avatar.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../data/models/user.dart';
import '../../../../data/models/user_role.dart';
import '../../../../data/mock/mock_seed.dart';
import '../../../../data/repositories/auth_repository.dart';
import '../../auth_flow.dart';

/// A3 · Google Credential Manager (simulado).
class GoogleCredentialScreen extends StatefulWidget {
  const GoogleCredentialScreen({super.key});

  @override
  State<GoogleCredentialScreen> createState() => _GoogleCredentialScreenState();
}

class _GoogleCredentialScreenState extends State<GoogleCredentialScreen> {
  final _auth = sl.get<AuthRepository>();
  bool _loading = false;

  Future<void> _choose(UserRole role) async {
    setState(() => _loading = true);
    final res = await _auth.loginAsDemo(role);
    if (!mounted) return;
    setState(() => _loading = false);
    res.when(
      ok: (session) => enterSession(context, session),
      err: (_) {},
    );
  }

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      header: const GkHeader(title: 'Gestor de credenciais', subtitle: 'Continuar no GesKitInfo'),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text('Escolha a conta para continuar', style: AppType.h2),
          const SizedBox(height: 16),
          if (_loading)
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 24),
              child: Center(child: CircularProgressIndicator(color: AppColors.primary)),
            )
          else ...[
            _AccountTile(user: MockSeed.ana, onTap: () => _choose(UserRole.solicitante)),
            const SizedBox(height: 10),
            _AccountTile(user: MockSeed.manuel, onTap: () => _choose(UserRole.tecnico)),
            const SizedBox(height: 16),
            GkButton(
              label: 'Usar outra conta (registo)',
              icon: Icons.person_add_alt_1_outlined,
              variant: GkButtonVariant.neutral,
              onPressed: () => Navigator.of(context).pushReplacementNamed(AppRoutes.registo),
            ),
            const SizedBox(height: 10),
            GkButton(
              label: 'Cancelar',
              variant: GkButtonVariant.text,
              onPressed: () => Navigator.of(context).maybePop(),
            ),
          ],
          const SizedBox(height: 16),
          const GkBanner(
            tone: GkBannerTone.info,
            message: 'Só são aceites contas institucionais @isptec.co.ao. O perfil é dado pelo servidor.',
          ),
        ],
      ),
    );
  }
}

class _AccountTile extends StatelessWidget {
  const _AccountTile({required this.user, required this.onTap});
  final User user;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.surfaceAlt,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.border),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(12),
          child: Row(
            children: [
              GkAvatar(initials: user.initials),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(user.name, style: AppType.label.copyWith(fontSize: 14)),
                    const SizedBox(height: 2),
                    Text('${user.email} • ${user.role.label}', style: AppType.caption, maxLines: 1, overflow: TextOverflow.ellipsis),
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
