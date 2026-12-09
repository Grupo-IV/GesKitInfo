import 'package:flutter/material.dart';
import '../theme/app_colors.dart';
import '../theme/app_typography.dart';

/// Vista de "QR code" **determinística** desenhada com [CustomPainter].
///
/// Não é um QR real: gera uma matriz credível (com os três quadrados de
/// posição) a partir do [data], mais o código numérico em grande por baixo
/// para introdução manual. Fica num único ficheiro, para ser trocado por um
/// QR real numa etapa posterior.
class QrCodeView extends StatelessWidget {
  const QrCodeView({
    super.key,
    required this.data,
    this.size = 200,
    this.showCode = true,
    this.caption,
  });

  /// Conteúdo codificado (ex.: "#0123" ou "EQ-0412").
  final String data;
  final double size;
  final bool showCode;
  final String? caption;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: Colors.white,
            borderRadius: BorderRadius.circular(20),
            border: Border.all(color: AppColors.border),
          ),
          child: SizedBox.square(
            dimension: size,
            child: CustomPaint(painter: _QrPainter(data)),
          ),
        ),
        if (showCode) ...[
          const SizedBox(height: 12),
          Text(data, style: AppType.codeLarge),
        ],
        if (caption != null) ...[
          const SizedBox(height: 4),
          Text(caption!, style: AppType.caption),
        ],
      ],
    );
  }
}

class _QrPainter extends CustomPainter {
  _QrPainter(this.data);

  final String data;
  static const int n = 25;

  @override
  void paint(Canvas canvas, Size size) {
    final cell = size.width / n;
    final dark = Paint()..color = AppColors.ink;

    final matrix = _buildMatrix(data);
    for (var r = 0; r < n; r++) {
      for (var c = 0; c < n; c++) {
        if (matrix[r][c]) {
          canvas.drawRect(
            Rect.fromLTWH(c * cell, r * cell, cell + 0.5, cell + 0.5),
            dark,
          );
        }
      }
    }
  }

  List<List<bool>> _buildMatrix(String seed) {
    final m = List.generate(n, (_) => List.filled(n, false));

    // Preenchimento pseudo-aleatório determinístico (hash tipo xorshift)
    var h = 2166136261;
    for (final code in seed.codeUnits) {
      h = (h ^ code) * 16777619 & 0x7fffffff;
    }
    int next() {
      h ^= (h << 13) & 0x7fffffff;
      h ^= h >> 17;
      h ^= (h << 5) & 0x7fffffff;
      return h & 0x7fffffff;
    }

    for (var r = 0; r < n; r++) {
      for (var c = 0; c < n; c++) {
        m[r][c] = next() % 100 < 46;
      }
    }

    // Quadrados de posição (finders) nos três cantos
    void finder(int top, int left) {
      for (var r = -1; r <= 7; r++) {
        for (var c = -1; c <= 7; c++) {
          final rr = top + r, cc = left + c;
          if (rr < 0 || cc < 0 || rr >= n || cc >= n) continue;
          final onBorder = (r == 0 || r == 6) && c >= 0 && c <= 6 ||
              (c == 0 || c == 6) && r >= 0 && r <= 6;
          final inCore = r >= 2 && r <= 4 && c >= 2 && c <= 4;
          m[rr][cc] = (r >= 0 && r <= 6 && c >= 0 && c <= 6) && (onBorder || inCore);
        }
      }
    }

    finder(0, 0);
    finder(0, n - 7);
    finder(n - 7, 0);
    return m;
  }

  @override
  bool shouldRepaint(covariant _QrPainter oldDelegate) => oldDelegate.data != data;
}
