import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../models/equipment.dart';
import '../repositories/equipment_repository.dart';
import 'mock_delay.dart';

class MockEquipmentRepository implements EquipmentRepository {
  MockEquipmentRepository(this._db);
  final MockDatabase _db;

  @override
  Future<List<Equipment>> all() async {
    await serverDelay();
    return List.unmodifiable(_db.equipments);
  }

  @override
  Future<Result<Equipment>> byCode(String code) async {
    await serverDelay();
    final eq = _db.equipmentByCode(code);
    return eq == null
        ? Err('Equipamento "$code" não encontrado.')
        : Ok(eq);
  }
}
