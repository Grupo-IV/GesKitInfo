import '../mock/mock_database.dart';
import '../models/reminder.dart';
import '../repositories/reminder_repository.dart';
import 'mock_delay.dart';

class MockReminderRepository implements ReminderRepository {
  MockReminderRepository(this._db);
  final MockDatabase _db;

  @override
  Future<List<Reminder>> all() async {
    await serverDelay();
    return List.unmodifiable(_db.reminders);
  }
}
