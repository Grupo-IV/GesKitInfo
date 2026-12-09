import 'package:flutter/material.dart';

import '../../../../core/routing/app_routes.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_banner.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../state/app_scope.dart';

/// X3 · Erros globais (sem ligação, sessão expirada, dados em cache).
class ErrosScreen extends StatelessWidget {
  const ErrosScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final offline = !state.online;
    final expired = state.sessionExpired;

    return GkScreenScaffold(
      header: const GkHeader(title: 'Estado da ligação', subtitle: 'Erros globais (X3)'),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (expired)
            const GkBanner(
              tone: GkBannerTone.danger,
              title: 'Sessão expirada',
              message: 'A sua sessão terminou. Inicie sessão novamente para continuar.',
            ),
          if (expired) const SizedBox(height: 12),
          if (offline)
            const GkBanner(
              tone: GkBannerTone.warning,
              title: 'Sem ligação',
              message: 'Está offline. Algumas acções (repasse online, sincronização) ficam indisponíveis.',
            ),
          if (offline) const SizedBox(height: 12),
          const GkBanner(
            tone: GkBannerTone.info,
            title: 'A mostrar dados em cache',
            message: 'Os dados apresentados podem não estar actualizados até a ligação ser reposta.',
          ),
          const SizedBox(height: 20),
          if (expired)
            GkButton(
              label: 'Iniciar sessão',
              icon: Icons.login_rounded,
              onPressed: () {
                state.logout();
                Navigator.of(context).pushNamedAndRemoveUntil(AppRoutes.login, (_) => false);
              },
            ),
          if (expired) const SizedBox(height: 10),
          GkButton(
            label: 'Tentar novamente',
            icon: Icons.refresh_rounded,
            variant: GkButtonVariant.neutral,
            onPressed: () {
              state.online = true;
              state.clearSessionExpired();
              Navigator.of(context).maybePop();
            },
          ),
          const SizedBox(height: 16),
          Text(
            'Dica: use o Painel de simulação no Perfil para alternar online/offline e forçar uma sessão expirada.',
            style: AppType.caption,
          ),
        ],
      ),
    );
  }
}
