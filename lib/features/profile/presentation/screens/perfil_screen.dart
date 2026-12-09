import 'package:flutter/material.dart';

import '../../../../core/di/service_locator.dart';
import '../../../../core/routing/app_routes.dart';
import '../../../../core/theme/app_colors.dart';
import '../../../../core/theme/app_typography.dart';
import '../../../../core/widgets/gk_avatar.dart';
import '../../../../core/widgets/gk_button.dart';
import '../../../../core/widgets/gk_card.dart';
import '../../../../core/widgets/gk_header.dart';
import '../../../../core/widgets/gk_screen_scaffold.dart';
import '../../../../core/widgets/gk_section_title.dart';
import '../../../../data/mock/mock_database.dart';
import '../../../../state/app_scope.dart';
import '../../../../state/app_state.dart';

/// P1 / P1t · Perfil (inclui logout e "Painel de simulação").
class PerfilScreen extends StatelessWidget {
  const PerfilScreen({super.key, this.inShell = false});

  final bool inShell;

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final isTecnico = state.profile == AppProfile.tecnico;

    return GkScreenScaffold(
      reserveBottomSpace: inShell,
      header: GkHeader(
        title: 'Perfil',
        subtitle: isTecnico ? 'Técnico DTI' : 'Solicitante',
        showBack: !inShell,
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              GkAvatar(initials: state.initials.isEmpty ? '?' : state.initials, size: 56),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(state.displayName, style: AppType.h2),
                    const SizedBox(height: 2),
                    Text(state.email, style: AppType.caption, maxLines: 1, overflow: TextOverflow.ellipsis),
                    const SizedBox(height: 6),
                    Container(
                      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3),
                      decoration: BoxDecoration(
                        color: AppColors.primarySoft,
                        borderRadius: BorderRadius.circular(9999),
                      ),
                      child: Text(
                        isTecnico ? 'Técnico DTI' : 'Solicitante',
                        style: AppType.caption.copyWith(color: AppColors.primaryDark, fontWeight: FontWeight.w600),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          GkCard(
            padding: const EdgeInsets.all(14),
            child: Column(
              children: [
                _kv('Área / Departamento', state.department),
                const Divider(height: 22),
                _kv('Perfil no servidor', isTecnico ? 'Técnico DTI' : 'Solicitante'),
                const Divider(height: 22),
                _kv('Sessão activa', '#89A4-VALID'),
              ],
            ),
          ),
          const SizedBox(height: 20),
          const GkSectionTitle(title: 'Estado e segurança'),
          const SizedBox(height: 10),
          GkCard(
            padding: EdgeInsets.zero,
            child: Column(
              children: [
                _MenuRow(
                  icon: Icons.notifications_none_rounded,
                  title: 'Lembretes de devolução (F4)',
                  subtitle: 'GPS + Wi-Fi/BLE do campus',
                  onTap: () => Navigator.of(context).pushNamed(
                    isTecnico ? AppRoutes.lembretes : AppRoutes.lembretes,
                  ),
                ),
                const Divider(height: 1),
                _MenuRow(
                  icon: Icons.place_outlined,
                  title: 'Localização',
                  subtitle: 'Detectar locais registados pelo DTI',
                  onTap: isTecnico ? () => Navigator.of(context).pushNamed(AppRoutes.locais) : null,
                ),
                const Divider(height: 1),
                const _MenuRow(
                  icon: Icons.wifi_tethering_rounded,
                  title: 'Wi-Fi Direct (Termite)',
                  subtitle: 'Pronto para repasse offline',
                ),
                const Divider(height: 1),
                const _MenuRow(
                  icon: Icons.verified_user_outlined,
                  title: 'Ligação segura',
                  subtitle: 'TLS + chave de assinatura do dispositivo',
                ),
              ],
            ),
          ),
          const SizedBox(height: 20),
          const _SimulationPanel(),
          const SizedBox(height: 20),
          GkButton(
            label: 'Terminar sessão',
            icon: Icons.logout_rounded,
            variant: GkButtonVariant.danger,
            onPressed: () {
              state.logout();
              Navigator.of(context).pushNamedAndRemoveUntil(AppRoutes.login, (_) => false);
            },
          ),
        ],
      ),
    );
  }

  Widget _kv(String k, String v) => Row(
        children: [
          Expanded(child: Text(k, style: AppType.caption)),
          const SizedBox(width: 12),
          Flexible(child: Text(v, textAlign: TextAlign.right, style: AppType.label.copyWith(fontSize: 13))),
        ],
      );
}

class _MenuRow extends StatelessWidget {
  const _MenuRow({required this.icon, required this.title, required this.subtitle, this.onTap});
  final IconData icon;
  final String title;
  final String subtitle;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          children: [
            Container(
              width: 40,
              height: 40,
              decoration: BoxDecoration(color: AppColors.primarySoft, borderRadius: BorderRadius.circular(12)),
              child: Icon(icon, color: AppColors.primary, size: 20),
            ),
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
            if (onTap != null) const Icon(Icons.chevron_right_rounded, color: AppColors.inkMuted),
          ],
        ),
      ),
    );
  }
}

/// Painel de simulação: permite demonstrar F4, X3 e o banner "Local detectado"
/// sem hardware real.
class _SimulationPanel extends StatelessWidget {
  const _SimulationPanel();

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        const GkSectionTitle(title: 'Simulação'),
        const SizedBox(height: 10),
        GkCard(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('Local actual', style: AppType.label),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final loc in SimLocation.values)
                    ChoiceChip(
                      label: Text(loc.label),
                      selected: state.simLocation == loc,
                      onSelected: (_) => state.simLocation = loc,
                      labelStyle: AppType.caption.copyWith(
                        color: state.simLocation == loc ? Colors.white : AppColors.ink,
                      ),
                      selectedColor: AppColors.primary,
                      backgroundColor: AppColors.surface,
                      side: const BorderSide(color: AppColors.border),
                    ),
                ],
              ),
              const Divider(height: 24),
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                value: state.online,
                onChanged: (v) => state.online = v,
                title: Text('Ligado à rede', style: AppType.label.copyWith(fontSize: 14)),
                subtitle: Text(state.online ? 'Online (servidor disponível)' : 'Offline', style: AppType.caption),
                activeThumbColor: AppColors.primary,
              ),
              const Divider(height: 8),
              const SizedBox(height: 8),
              Row(
                children: [
                  Expanded(
                    child: GkButton(
                      label: 'Forçar sessão expirada',
                      variant: GkButtonVariant.neutral,
                      onPressed: () {
                        state.forceSessionExpired();
                        Navigator.of(context).pushNamed(AppRoutes.erros);
                      },
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 10),
              GkButton(
                label: 'Repor dados de origem',
                icon: Icons.restart_alt_rounded,
                variant: GkButtonVariant.neutral,
                onPressed: () {
                  sl.get<MockDatabase>().reset();
                  state.simLocation = SimLocation.dtiCentral;
                  state.online = true;
                  state.clearSessionExpired();
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('Dados de simulação repostos.')),
                  );
                },
              ),
            ],
          ),
        ),
      ],
    );
  }
}
