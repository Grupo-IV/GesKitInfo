import '../../core/utils/result.dart';
import '../models/equipment.dart';

/// Catálogo de equipamentos.
abstract interface class EquipmentRepository {
  Future<List<Equipment>> all();
  Future<Result<Equipment>> byCode(String code);
}
