import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_radius.dart';

/// Estrutura base de uma tela do GesKitInfo.
///
/// Fundo roxo com [header] no topo e um painel branco de cantos superiores
/// arredondados a sobrepor o header. Opcionalmente, uma barra de navegação
/// flutuante ([bottomNav]) e/ou um rodapé fixo ([footer]).
class GkScreenScaffold extends StatelessWidget {
  const GkScreenScaffold({
    super.key,
    required this.header,
    required this.body,
    this.bottomNav,
    this.footer,
    this.scrollable = true,
    this.bodyPadding = const EdgeInsets.fromLTRB(16, 20, 16, 24),
    this.reserveBottomSpace = false,
  });

  final Widget header;
  final Widget body;

  /// Barra de navegação flutuante (sobrepõe o conteúdo, canto inferior).
  final Widget? bottomNav;

  /// Reserva espaço inferior para uma nav flutuante desenhada por cima (shell),
  /// sem renderizar a própria nav.
  final bool reserveBottomSpace;

  /// Rodapé fixo (ex.: botões de acção) ancorado ao fundo do painel branco.
  final Widget? footer;

  final bool scrollable;
  final EdgeInsets bodyPadding;

  @override
  Widget build(BuildContext context) {
    // Deixa espaço para a nav flutuante não tapar o conteúdo.
    final effectivePadding = (bottomNav != null || reserveBottomSpace)
        ? bodyPadding.copyWith(bottom: bodyPadding.bottom + 88)
        : bodyPadding;

    Widget content = Padding(
      padding: effectivePadding,
      child: body,
    );
    if (scrollable) {
      content = SingleChildScrollView(
        padding: effectivePadding,
        child: body,
      );
    }

    final sheet = Container(
      width: double.infinity,
      decoration: const BoxDecoration(
        color: AppColors.surface,
        borderRadius: AppRadius.sheetTop,
      ),
      clipBehavior: Clip.antiAlias,
      child: Column(
        children: [
          Expanded(child: content),
          if (footer != null)
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
              child: footer!,
            ),
        ],
      ),
    );

    return Scaffold(
      backgroundColor: AppColors.primary,
      body: SafeArea(
        bottom: false,
        child: Column(
          children: [
            header,
            Expanded(
              child: Stack(
                children: [
                  Positioned.fill(child: sheet),
                  if (bottomNav != null)
                    Positioned(
                      left: 16,
                      right: 16,
                      bottom: 16,
                      child: bottomNav!,
                    ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
