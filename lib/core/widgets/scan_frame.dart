import 'package:flutter/material.dart';
import '../theme/app_colors.dart';

/// Moldura de câmara simulada: quadrado escuro com cantos em L e uma linha de
/// leitura animada. Não acede à câmara real (Etapa 2 é só GUI).
class ScanFrame extends StatefulWidget {
  const ScanFrame({super.key, this.size = 240});

  final double size;

  @override
  State<ScanFrame> createState() => _ScanFrameState();
}

class _ScanFrameState extends State<ScanFrame> with SingleTickerProviderStateMixin {
  late final AnimationController _c;

  @override
  void initState() {
    super.initState();
    _c = AnimationController(vsync: this, duration: const Duration(seconds: 2))
      ..repeat(reverse: true);
  }

  @override
  void dispose() {
    _c.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return SizedBox.square(
      dimension: widget.size,
      child: Stack(
        children: [
          Positioned.fill(
            child: Container(
              decoration: BoxDecoration(
                color: AppColors.primaryDark,
                borderRadius: BorderRadius.circular(24),
              ),
            ),
          ),
          Positioned.fill(
            child: CustomPaint(painter: _CornersPainter()),
          ),
          Positioned.fill(
            child: AnimatedBuilder(
              animation: _c,
              builder: (context, _) {
                final t = Curves.easeInOut.transform(_c.value);
                return Align(
                  alignment: Alignment(0, -0.7 + 1.4 * t),
                  child: Container(
                    margin: const EdgeInsets.symmetric(horizontal: 28),
                    height: 2,
                    decoration: BoxDecoration(
                      color: AppColors.accent,
                      boxShadow: [
                        BoxShadow(color: AppColors.accent.withValues(alpha: 0.6), blurRadius: 8),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
          Center(
            child: Icon(
              Icons.qr_code_scanner_rounded,
              size: 40,
              color: Colors.white.withValues(alpha: 0.25),
            ),
          ),
        ],
      ),
    );
  }
}

class _CornersPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()
      ..color = AppColors.accent
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round;
    const len = 28.0;
    const inset = 18.0;
    // Cantos em L
    final w = size.width, h = size.height;
    // superior esquerdo
    canvas.drawPath(Path()..moveTo(inset, inset + len)..lineTo(inset, inset)..lineTo(inset + len, inset), p);
    // superior direito
    canvas.drawPath(Path()..moveTo(w - inset - len, inset)..lineTo(w - inset, inset)..lineTo(w - inset, inset + len), p);
    // inferior esquerdo
    canvas.drawPath(Path()..moveTo(inset, h - inset - len)..lineTo(inset, h - inset)..lineTo(inset + len, h - inset), p);
    // inferior direito
    canvas.drawPath(Path()..moveTo(w - inset - len, h - inset)..lineTo(w - inset, h - inset)..lineTo(w - inset, h - inset - len), p);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
