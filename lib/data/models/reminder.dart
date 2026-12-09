/// Severidade de um lembrete de devolução (F4).
enum ReminderLevel { info, atrasada }

/// Lembrete de devolução apresentado ao utilizador (F4).
class Reminder {
  const Reminder({
    required this.id,
    required this.requestId,
    required this.title,
    required this.message,
    required this.level,
    required this.createdAt,
    this.viaEmail = false,
  });

  final String id;
  final String requestId;
  final String title;
  final String message;
  final ReminderLevel level;
  final DateTime createdAt;

  /// Para pedidos ATRASADA, o lembrete também é enviado por email (simulado).
  final bool viaEmail;
}
