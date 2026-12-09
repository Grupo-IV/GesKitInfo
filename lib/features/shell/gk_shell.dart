import 'package:flutter/material.dart';
import '../../core/theme/app_colors.dart';
import '../../core/widgets/gk_bottom_nav.dart';

/// Shell reutilizável: empilha as páginas de separador num [IndexedStack] e
/// desenha uma única [GkBottomNav] flutuante por cima, com FAB central.
///
/// Cada página deve ser construída com `reserveBottomSpace: true` para não
/// ficar tapada pela nav.
class GkShell extends StatefulWidget {
  const GkShell({
    super.key,
    required this.pages,
    required this.items,
    required this.centerIcon,
    required this.onCenterTap,
    this.centerTooltip,
    this.initialIndex = 0,
  });

  final List<Widget> pages;
  final List<GkNavItem> items;
  final IconData centerIcon;
  final VoidCallback onCenterTap;
  final String? centerTooltip;
  final int initialIndex;

  @override
  State<GkShell> createState() => _GkShellState();
}

class _GkShellState extends State<GkShell> {
  late int _index = widget.initialIndex;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.primary,
      body: Stack(
        children: [
          IndexedStack(index: _index, children: widget.pages),
          Positioned(
            left: 16,
            right: 16,
            bottom: 16 + MediaQuery.of(context).padding.bottom,
            child: GkBottomNav(
              items: widget.items,
              currentIndex: _index,
              onTap: (i) => setState(() => _index = i),
              centerAction: widget.centerIcon,
              onCenterTap: widget.onCenterTap,
              centerTooltip: widget.centerTooltip,
            ),
          ),
        ],
      ),
    );
  }
}
