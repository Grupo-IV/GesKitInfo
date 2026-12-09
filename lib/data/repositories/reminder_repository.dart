import '../models/reminder.dart';

/// Lembretes de devolução (F4).
abstract interface class ReminderRepository {
  Future<List<Reminder>> all();
}
