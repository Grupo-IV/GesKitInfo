/// Formatação de datas em português (ex.: "08 Dez 2026 • 10:15").
abstract final class DatePt {
  static const _meses = [
    'Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun',
    'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez',
  ];

  static String _pad(int v) => v.toString().padLeft(2, '0');

  /// "08 Dez 2026"
  static String date(DateTime d) => '${_pad(d.day)} ${_meses[d.month - 1]} ${d.year}';

  /// "10:15"
  static String time(DateTime d) => '${_pad(d.hour)}:${_pad(d.minute)}';

  /// "08 Dez 2026 • 10:15"
  static String dateTime(DateTime d) => '${date(d)} • ${time(d)}';

  /// "08 Dez" (curto)
  static String dayMonth(DateTime d) => '${_pad(d.day)} ${_meses[d.month - 1]}';
}
