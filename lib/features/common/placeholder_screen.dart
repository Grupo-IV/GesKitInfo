import 'package:flutter/material.dart';
import '../../core/widgets/gk_empty_state.dart';
import '../../core/widgets/gk_header.dart';
import '../../core/widgets/gk_screen_scaffold.dart';

/// Tela temporária durante a construção incremental. É substituída pela tela
/// real na branch da respectiva funcionalidade.
class PlaceholderScreen extends StatelessWidget {
  const PlaceholderScreen({
    super.key,
    required this.title,
    this.subtitle,
    this.inShell = false,
    this.showBack = true,
  });

  final String title;
  final String? subtitle;
  final bool inShell;
  final bool showBack;

  @override
  Widget build(BuildContext context) {
    return GkScreenScaffold(
      reserveBottomSpace: inShell,
      header: GkHeader(title: title, subtitle: subtitle, showBack: showBack),
      scrollable: false,
      body: const GkEmptyState(
        title: 'Em construção',
        message: 'Esta tela será ligada na branch da funcionalidade correspondente.',
        icon: Icons.construction_outlined,
      ),
    );
  }
}
