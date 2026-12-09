import 'package:flutter/widgets.dart';

/// Notificações/lembretes (F4). Na Etapa 2 mostram-se na própria UI; as
/// notificações push e emails reais entram nas etapas seguintes.
abstract interface class NotificationService {
  /// Mostra um lembrete na UI (ex.: SnackBar).
  void showReminder(BuildContext context, String message);
}
