import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_radius.dart';
import '../theme/app_typography.dart';

/// Tela de sucesso: cabeçalho centrado (ícone em círculo, sobretítulo e
/// título) sobre o painel branco com o [body] e os [actions] no fundo.
///
/// Usada por S5, S11, S13, T4, T6, R4…
class GkSuccessView extends StatelessWidget {
  const GkSuccessView({
    super.key,
    required this.title,
    required this.body,
    this.overline = 'Operação realizada com sucesso',
    this.icon = Icons.check_circle_outline_rounded,
    this.iconBackground = AppColors.accent,
    this.iconColor = AppColors.ink,
    this.actions = const [],
  });

  final String title;
  final Widget body;
  final String overline;
  final IconData icon;
  final Color iconBackground;
  final Color iconColor;
  final List<Widget> actions;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.primary,
      body: SafeArea(
        bottom: false,
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 24, 16, 24),
              child: Column(
                children: [
                  Container(
                    width: 64,
                    height: 64,
                    decoration: BoxDecoration(
                      color: iconBackground,
                      shape: BoxShape.circle,
                    ),
                    child: Icon(icon, size: 34, color: iconColor),
                  ),
                  const SizedBox(height: 12),
                  Text(
                    overline.toUpperCase(),
                    textAlign: TextAlign.center,
                    style: AppType.caption.copyWith(
                      color: AppColors.accent,
                      fontSize: 11,
                      height: 14 / 11,
                      fontWeight: FontWeight.w600,
                      letterSpacing: 0.8,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    title,
                    textAlign: TextAlign.center,
                    style: AppType.h1.copyWith(
                      color: Colors.white,
                      fontSize: 24,
                      height: 30 / 24,
                      letterSpacing: -0.25,
                    ),
                  ),
                ],
              ),
            ),
            Expanded(
              child: Container(
                width: double.infinity,
                decoration: const BoxDecoration(
                  color: AppColors.surface,
                  borderRadius: AppRadius.sheetTop,
                ),
                clipBehavior: Clip.antiAlias,
                child: Column(
                  children: [
                    Expanded(
                      child: SingleChildScrollView(
                        padding: const EdgeInsets.fromLTRB(16, 20, 16, 16),
                        child: body,
                      ),
                    ),
                    if (actions.isNotEmpty)
                      Padding(
                        padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
                        child: Column(
                          children: [
                            for (var i = 0; i < actions.length; i++) ...[
                              if (i > 0) const SizedBox(height: 10),
                              actions[i],
                            ],
                          ],
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Secção de detalhe com linhas separadas por divisórias (usada nas telas de
/// sucesso e detalhe).
class GkDetailSection extends StatelessWidget {
  const GkDetailSection({super.key, required this.rows, this.color, this.border});

  final List<(String, String)> rows;
  final Color? color;
  final Color? border;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: color ?? AppColors.surfaceAlt,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: border ?? AppColors.border),
      ),
      child: Column(
        children: [
          for (var i = 0; i < rows.length; i++) ...[
            if (i > 0)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 11),
                child: Divider(height: 1),
              ),
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Expanded(
                  flex: 4,
                  child: Text(rows[i].$1, style: AppType.caption),
                ),
                const SizedBox(width: 12),
                Expanded(
                  flex: 5,
                  child: Text(
                    rows[i].$2,
                    textAlign: TextAlign.right,
                    style: AppType.label.copyWith(fontSize: 14, height: 20 / 14),
                  ),
                ),
              ],
            ),
          ],
        ],
      ),
    );
  }
}
