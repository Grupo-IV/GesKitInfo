import 'package:flutter/material.dart';
import '../theme/app_colors.dart';

/// Logo "Ciclo" do GesKitInfo, desenhado com [CustomPainter] (sem SVG).
///
/// viewBox 48×48 do protótipo: rect de fundo escuro, arco circular branco e
/// seta âmbar, sugerindo o ciclo de empréstimo/devolução.
class GkLogo extends StatelessWidget {
  const GkLogo({super.key, this.size = 48});

  final double size;

  @override
  Widget build(BuildContext context) {
    return SizedBox.square(
      dimension: size,
      child: CustomPaint(painter: _CicloPainter()),
    );
  }
}

class _CicloPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final s = size.width / 48.0;
    canvas.save();
    canvas.scale(s, s);

    // Fundo arredondado
    final bg = Paint()..color = AppColors.logoBg;
    final rrect = RRect.fromRectAndRadius(
      const Rect.fromLTWH(0, 0, 48, 48),
      const Radius.circular(12),
    );
    canvas.drawRRect(rrect, bg);

    // Arco branco: M28.1 13.7 A12 12 0 1 0 36 25 H25
    final arc = Path()
      ..moveTo(28.1, 13.7)
      ..arcToPoint(
        const Offset(36, 25),
        radius: const Radius.circular(12),
        largeArc: true,
        clockwise: false,
      )
      ..lineTo(25, 25);
    final arcPaint = Paint()
      ..style = PaintingStyle.stroke
      ..color = Colors.white
      ..strokeWidth = 3.6
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(arc, arcPaint);

    // Seta âmbar: M29.2 10.4 l3.4 3.3 -3.4 3.3
    final arrow = Path()
      ..moveTo(29.2, 10.4)
      ..relativeLineTo(3.4, 3.3)
      ..relativeLineTo(-3.4, 3.3);
    final arrowPaint = Paint()
      ..style = PaintingStyle.stroke
      ..color = AppColors.logoArrow
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(arrow, arrowPaint);

    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
